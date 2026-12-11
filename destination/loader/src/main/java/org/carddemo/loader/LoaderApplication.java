package org.carddemo.loader;

import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.carddemo.sharedcore.file.table.TableMap;
import org.carddemo.sharedcore.file.table.TableMap.Table;
import org.carddemo.sharedcore.file.table.TableRecords;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Entry point of the loader application. It always applies the migrations (Flyway), then (the tables and their records
 * through {@link TableMap} and {@link TableRecords} of the shared core):
 *
 * <pre>
 *   (no argument)                  nothing else
 *   load                           every table of tables.json that has sample data and is empty is loaded from the
 *                                  legacy file under $LEGACY_DIR (default /legacy, mounted read-only); a table that
 *                                  already holds rows is reported and left as it is; then, under the same rule, the
 *                                  rows the DB2 control cards insert ({@link Db2InsertCards}); then, under the same
 *                                  rule, the IMS database DBPAUTP0 from its unload file ({@link ImsDatabaseLoader})
 *   unload &lt;schema.table&gt; &lt;file&gt;   the rows of the table written as records, in key order
 *   unload DBPAUTP0 &lt;file&gt;         the IMS database written as its unload file
 * </pre>
 */
@SpringBootApplication
public class LoaderApplication {

    public static void main(String[] args) {
        System.exit(SpringApplication.exit(SpringApplication.run(LoaderApplication.class, args)));
    }

    @Bean
    ApplicationRunner commands(JdbcTemplate jdbc) {
        return args -> run(args, new TableRecords(jdbc), TableMap.fromResource(), new Db2InsertCards(jdbc),
                new ImsDatabaseLoader(jdbc, ImsDatabaseLoader.segmentMap()));
    }

    static void run(ApplicationArguments args, TableRecords loader, TableMap map, Db2InsertCards cards,
            ImsDatabaseLoader ims) throws Exception {
        List<String> words = args.getNonOptionArgs();
        if (words.isEmpty()) {
            return;
        }
        switch (words.getFirst()) {
            case "load" -> {
                Path legacy = Path.of(System.getenv().getOrDefault("LEGACY_DIR", "/legacy"));
                for (Table t : map.tables()) {
                    if (t.sample() == null) {
                        System.out.println("loader: " + t.qualifiedName() + ": no sample data in the legacy");
                    } else if (loader.count(t) > 0) {
                        System.out.println("loader: " + t.qualifiedName() + ": already holds " + loader.count(t) + " rows, left as it is");
                    } else {
                        int n = loader.load(t, legacy.resolve(t.sample()));
                        System.out.println("loader: " + t.qualifiedName() + ": " + n + " rows from " + t.sample());
                    }
                }
                cards.load(legacy);
                if (ims.count() > 0) {
                    System.out.println("loader: " + ImsDatabaseLoader.DATABASE + ": already holds " + ims.count() + " roots, left as it is");
                } else {
                    ImsDatabaseLoader.Loaded n = ims.load(legacy.resolve(ImsDatabaseLoader.SAMPLE));
                    System.out.println("loader: " + ImsDatabaseLoader.DATABASE + ": " + n.roots() + " roots and " + n.children()
                            + " children from " + ImsDatabaseLoader.SAMPLE);
                }
            }
            case "unload" -> {
                if (words.size() != 3) {
                    throw new IllegalArgumentException("usage: unload <schema.table>|" + ImsDatabaseLoader.DATABASE + " <file>");
                }
                if (words.get(1).equals(ImsDatabaseLoader.DATABASE)) {
                    try (OutputStream out = Files.newOutputStream(Path.of(words.get(2)))) {
                        ImsDatabaseLoader.Loaded n = ims.unload(out);
                        System.out.println("loader: " + ImsDatabaseLoader.DATABASE + ": " + n.roots() + " roots and " + n.children()
                                + " children to " + words.get(2));
                    }
                    return;
                }
                Table t = map.table(words.get(1));
                try (OutputStream out = Files.newOutputStream(Path.of(words.get(2)))) {
                    System.out.println("loader: " + t.qualifiedName() + ": " + loader.unload(t, out) + " records to " + words.get(2));
                }
            }
            default -> throw new IllegalArgumentException("unknown command " + words.getFirst() + " (load, unload)");
        }
    }
}
