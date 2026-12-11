package org.carddemo.online;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * The resource definitions of the region: every {@code DEFINE TRANSACTION} and {@code DEFINE FILE} of the CSDs the
 * region installs ({@code legacy/app/csd/CARDDEMO.CSD}, {@code app-authorization-ims-db2-mq/csd/CRDDEMO2.csd},
 * {@code app-transaction-type-db2/csd/CRDDEMOD.csd}, and {@code app-vsam-mq/csd/CRDDEMOM.csd}, added by the unit of the
 * queue listeners, online-queue-edges, decision G2), as the two tables {@code csd-transactions.tsv} and
 * {@code csd-files.tsv} of this package carry them, each row with the file and line of its definition.
 */
public final class Csd {

    /** DEFINE TRANSACTION(id) PROGRAM(program). */
    public record TransactionDefinition(String transactionId, String program, String source) {
    }

    /** DEFINE FILE(name) STATUS(status) OPENTIME(openTime). */
    public record FileDefinition(String file, String status, String openTime, String source) {

        /** STATUS(ENABLED): online requests may use the file; OPENTIME(FIRSTREF) opens it on the first one. */
        public boolean enabled() {
            return status.equals("ENABLED");
        }
    }

    private final Map<String, TransactionDefinition> transactions;
    private final Map<String, FileDefinition> files;

    Csd(List<TransactionDefinition> transactions, List<FileDefinition> files) {
        this.transactions = index(transactions, TransactionDefinition::transactionId);
        this.files = index(files, FileDefinition::file);
    }

    /** The definitions of the region, from the two tables of this package. */
    public static Csd installed() {
        return new Csd(rows("csd-transactions.tsv", r -> new TransactionDefinition(r[0], r[1], r[2])),
                rows("csd-files.tsv", r -> new FileDefinition(r[0], r[1], r[2], r[3])));
    }

    public List<TransactionDefinition> transactions() {
        return List.copyOf(transactions.values());
    }

    public List<FileDefinition> files() {
        return List.copyOf(files.values());
    }

    public Optional<TransactionDefinition> transaction(String transactionId) {
        return Optional.ofNullable(transactions.get(transactionId));
    }

    private static <T> Map<String, T> index(List<T> rows, Function<T, String> key) {
        Map<String, T> out = new LinkedHashMap<>();
        for (T row : rows) {
            if (out.put(key.apply(row), row) != null) {
                throw new IllegalStateException("defined twice in the CSDs: " + key.apply(row));
            }
        }
        return out;
    }

    private static <T> List<T> rows(String resource, Function<String[], T> row) {
        List<T> out = new ArrayList<>();
        try (InputStream in = Csd.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("missing resource " + resource);
            }
            BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            for (String line = r.readLine(); line != null; line = r.readLine()) {
                if (!line.isBlank() && !line.startsWith("#")) {
                    out.add(row.apply(line.split("\t")));
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return out;
    }
}
