package org.carddemo.batch.dataset;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.carddemo.sharedcore.file.table.TableMap;
import org.carddemo.sharedcore.file.table.TableMap.Table;
import org.carddemo.sharedcore.file.table.TableRecords;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Where every dataset a job names is kept: the catalog of the system.
 *
 * <ul>
 *   <li>A VSAM cluster that has a table in {@code data/tables.json} (packaged unchanged in the shared core, decision
 *       D17; its {@code entity} is the cluster name) is that table. A path over an alternate index of the cluster
 *       ({@code AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX.PATH}, {@code legacy/app/jcl/INTCALC.jcl:31-32}) is the table of
 *       its base cluster ({@code ...CARDXREF.VSAM.KSDS}): the table answers reads by the alternate key itself.</li>
 *   <li>Whether a cluster is defined is kept here, in memory, for the life of the runner (decision JR3). Every
 *       cluster starts defined, as the loader creates every table; IDCAMS DELETE removes its rows and marks it not
 *       defined, DEFINE marks it defined again ({@code legacy/app/jcl/TRANBKP.jcl} STEP05 then STEP10). An alternate
 *       index is deleted with its base cluster and is not defined again by a DEFINE of the cluster; a path is deleted
 *       with its alternate index. IDCAMS DEFINE ALTERNATEINDEX and DEFINE PATH define them again; BLDINDEX rebuilds
 *       the index: the duplicates of its non-unique key come back in primary-key order (decision S11,
 *       {@code legacy/app/jcl/TRANIDX.jcl:52}).</li>
 *   <li>Any other dataset is a file under the root folder, named as the dataset; a generation of a generation data
 *       group is {@code <base>/G<nnnn>V00} under the root, as z/OS names generations.</li>
 *   <li>A generation data group defined by IDCAMS DEFINE GENERATIONDATAGROUP ({@code legacy/app/jcl/DEFGDGB.jcl}) has
 *       its definition in {@code <base>/GDG.BASE} under the root, on the datasets volume, so that it outlives the run
 *       that defined it (each job of the product runs in a process of its own; decision DJ2). A group with no
 *       definition takes generations without a limit, as before this unit (decision DJ3).</li>
 * </ul>
 */
public final class Catalog {

    private static final Pattern GENERATION = Pattern.compile("G(\\d{4})V00");
    /** The file of a group's definition, beside its generations. */
    static final String GROUP_DEFINITION = "GDG.BASE";
    /** Where a generation rolled off a group defined NOSCRATCH goes: out of the catalog, its data kept. */
    static final String UNCATALOGUED = ".uncatalogued";

    private final Path root;
    private final TableMap tables;
    private final JdbcTemplate jdbc;
    private final Map<String, Boolean> clusterDefined = new HashMap<>();
    private final Map<String, Boolean> indexDefined = new HashMap<>();
    private final Map<String, Boolean> pathDefined = new HashMap<>();

    public Catalog(Path root, TableMap tables, JdbcTemplate jdbc) {
        this.root = root;
        this.tables = tables;
        this.jdbc = jdbc;
    }

    public Path root() {
        return root;
    }

    public TableMap tables() {
        return tables;
    }

    public JdbcTemplate jdbc() {
        return jdbc;
    }

    /** The table of a cluster name or of a path over one of its alternate indexes; empty for any other dataset. */
    public Optional<Table> table(String dsn) {
        return tables.tables().stream().filter(t -> t.entity().equals(baseCluster(dsn))).findFirst();
    }

    /** {@code X.AIX.PATH} and {@code X.AIX} are over cluster {@code X.KSDS}; any other name is itself. */
    static String baseCluster(String dsn) {
        if (dsn.endsWith(".AIX.PATH")) {
            return dsn.substring(0, dsn.length() - ".AIX.PATH".length()) + ".KSDS";
        }
        if (dsn.endsWith(".AIX")) {
            return dsn.substring(0, dsn.length() - ".AIX".length()) + ".KSDS";
        }
        return dsn;
    }

    /** Whether {@code dsn} names an alternate index (not its path) of a cluster that has a table. */
    public boolean isAlternateIndex(String dsn) {
        return dsn.endsWith(".AIX") && table(dsn).isPresent();
    }

    public synchronized boolean clusterDefined(String dsn) {
        return clusterDefined.getOrDefault(table(dsn).orElseThrow().entity(), true);
    }

    public synchronized boolean alternateIndexDefined(String dsn) {
        String base = table(dsn).orElseThrow().entity();
        return indexDefined.getOrDefault(base, clusterDefined.getOrDefault(base, true));
    }

    /** Whether the path over the alternate index of the cluster of {@code dsn} is defined. */
    public synchronized boolean pathDefined(String dsn) {
        String base = table(dsn).orElseThrow().entity();
        return pathDefined.getOrDefault(base, alternateIndexDefined(dsn));
    }

    /** IDCAMS DELETE of a cluster: its records go, and with it its alternate indexes and their paths. */
    public synchronized void deleteCluster(String dsn) {
        Table t = table(dsn).orElseThrow();
        jdbc.execute("TRUNCATE " + t.qualifiedName());
        clusterDefined.put(t.entity(), false);
        indexDefined.put(t.entity(), false);
        pathDefined.put(t.entity(), false);
    }

    /** IDCAMS DELETE of an alternate index: its paths go with it. */
    public synchronized void deleteAlternateIndex(String dsn) {
        indexDefined.put(table(dsn).orElseThrow().entity(), false);
        pathDefined.put(table(dsn).orElseThrow().entity(), false);
    }

    /** IDCAMS DEFINE ALTERNATEINDEX: the index is defined, empty until BLDINDEX builds it. */
    public synchronized void defineAlternateIndex(String dsn) {
        indexDefined.put(table(dsn).orElseThrow().entity(), true);
    }

    /** IDCAMS DEFINE PATH over an alternate index. */
    public synchronized void definePath(String dsn) {
        pathDefined.put(table(dsn).orElseThrow().entity(), true);
    }

    /**
     * IDCAMS BLDINDEX: the alternate index of the cluster of {@code dsn} built again from the cluster, read in key
     * order, so the duplicates of its non-unique key are in primary-key order, and records inserted afterwards come
     * after them (decision S11). The insertion sequence ({@code ins_seq}) is given again by unloading the rows in key
     * order and loading them back in that order, in one transaction ({@link TableRecords}, the same records REPRO
     * copies); nothing else of a row changes. Returns the number of records read.
     */
    public synchronized int rebuildAlternateIndex(String dsn) {
        Table t = table(dsn).orElseThrow();
        TableRecords rows = new TableRecords(jdbc);
        TransactionTemplate tx = new TransactionTemplate(new DataSourceTransactionManager(jdbc.getDataSource()));
        Integer n = tx.execute(status -> {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try {
                rows.unload(t, out);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            byte[] data = out.toByteArray();
            List<byte[]> records = new ArrayList<>();
            for (int i = 0; i < data.length; i += t.recordLength()) {
                records.add(Arrays.copyOfRange(data, i, i + t.recordLength()));
            }
            jdbc.execute("TRUNCATE " + t.qualifiedName());
            return rows.load(t, records);
        });
        return n == null ? 0 : n;
    }

    /** IDCAMS DEFINE CLUSTER: an empty cluster. */
    public synchronized void defineCluster(String dsn) {
        Table t = table(dsn).orElseThrow();
        jdbc.execute("TRUNCATE " + t.qualifiedName());
        clusterDefined.put(t.entity(), true);
    }

    /** Marks a cluster defined (an OPEN OUTPUT of a program allocated it). */
    public synchronized void clusterAllocated(String dsn) {
        clusterDefined.put(table(dsn).orElseThrow().entity(), true);
    }

    /** The file of a dataset that is not a cluster. */
    public Path file(String dsn) {
        return root.resolve(dsn);
    }

    /** The file of absolute generation {@code number} of group {@code base}. */
    public Path generation(String base, int number) {
        return root.resolve(base).resolve(String.format("G%04dV00", number));
    }

    /** The highest generation catalogued in the group; 0 when it has none. */
    public int latestGeneration(String base) {
        return generations(base).stream().mapToInt(Integer::intValue).max().orElse(0);
    }

    /** The absolute numbers of the generations catalogued in the group, oldest first. */
    public List<Integer> generations(String base) {
        Path dir = root.resolve(base);
        if (!Files.isDirectory(dir)) {
            return List.of();
        }
        try (Stream<Path> files = Files.list(dir)) {
            return files.map(p -> GENERATION.matcher(p.getFileName().toString())).filter(Matcher::matches)
                    .map(m -> Integer.parseInt(m.group(1))).sorted().toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * The definition of a generation data group: how many generations it keeps, and whether a generation rolled off
     * is deleted (SCRATCH) or only removed from the catalog (NOSCRATCH, the default of IDCAMS).
     */
    public record GroupDefinition(int limit, boolean scratch) {
    }

    /** The definition of the group, if IDCAMS defined it. */
    public Optional<GroupDefinition> generationGroup(String base) {
        Path f = root.resolve(base).resolve(GROUP_DEFINITION);
        if (!Files.isRegularFile(f)) {
            return Optional.empty();
        }
        try {
            String[] words = Files.readString(f, StandardCharsets.US_ASCII).strip().split("\\s+");
            return Optional.of(new GroupDefinition(Integer.parseInt(words[0].substring("LIMIT=".length())),
                    words.length > 1 && words[1].equals("SCRATCH")));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** IDCAMS DEFINE GENERATIONDATAGROUP; false, and nothing changed, when the group is defined already. */
    public synchronized boolean defineGenerationGroup(String base, GroupDefinition definition) {
        if (generationGroup(base).isPresent()) {
            return false;
        }
        Path f = root.resolve(base).resolve(GROUP_DEFINITION);
        try {
            Files.createDirectories(f.getParent());
            Files.writeString(f, "LIMIT=" + definition.limit() + " " + (definition.scratch() ? "SCRATCH" : "NOSCRATCH") + "\n",
                    StandardCharsets.US_ASCII);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return true;
    }

    /**
     * A new generation has been catalogued: while the group holds more generations than its limit, the oldest is
     * rolled off, deleted if the group is SCRATCH, else moved out of the catalog to {@code .uncatalogued/} under the
     * root, its data kept. Nothing happens to a group with no definition (decision DJ3). Returns the generations
     * rolled off.
     */
    public synchronized List<Integer> rollOff(String base) {
        Optional<GroupDefinition> d = generationGroup(base);
        List<Integer> gone = new ArrayList<>();
        if (d.isEmpty()) {
            return gone;
        }
        List<Integer> all = generations(base);
        for (int i = 0; all.size() - i > d.get().limit(); i++) {
            int g = all.get(i);
            Path p = generation(base, g);
            try {
                if (d.get().scratch()) {
                    Files.delete(p);
                } else {
                    Path to = root.resolve(UNCATALOGUED).resolve(base + "." + p.getFileName());
                    Files.createDirectories(to.getParent());
                    Files.move(p, to, StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
            gone.add(g);
        }
        return gone;
    }
}
