package org.carddemo.paritytests;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.carddemo.loader.TableMap.Table;
import tools.jackson.databind.JsonNode;

/**
 * What the scenario harness reads of the earlier steps: the data stores and their names ({@code data/stores.json}),
 * the screen inventory ({@code data/screens.json}), the files each batch program declares
 * ({@code references/plan.json}), and the transactions of the CSD ({@code legacy/app/**}{@code /csd}).
 */
final class MethodData {

    private MethodData() {
    }

    /** A store of the legacy: its entity, kind (file, table, hierarchical), organization, layout, names, users. */
    record Store(String entity, String kind, String organization, String layout, List<String> names, List<String> users, String sample,
            List<Key> keys) {
    }

    /** A key of a keyed file: the primary key first, then the alternate keys. */
    record Key(int offset, int length) {
    }

    /**
     * A named field of a map: its length, its initial text, whether the user can type into it (not ASKIP or PROT), and
     * whether the map sets its modified data tag (FSET), so that it is sent back with the key even when protected.
     */
    record MapField(String name, int length, String initial, boolean input, boolean fset) {
    }

    private static List<Store> stores;
    private static Map<String, Map<String, MapField>> maps;
    private static Map<String, String> transactionOf;

    static synchronized List<Store> stores() {
        if (stores == null) {
            stores = new ArrayList<>();
            for (JsonNode s : Json.items(Json.read(Env.methodData().resolve("stores.json")).get("stores"))) {
                List<String> users = new ArrayList<>();
                Json.items(s.get("readers")).forEach(x -> users.add(x.asString()));
                Json.items(s.get("writers")).forEach(x -> users.add(x.asString()));
                List<Key> keys = new ArrayList<>();
                if (s.path("key").has("offset")) {
                    keys.add(new Key(s.get("key").get("offset").asInt(), s.get("key").get("length").asInt()));
                }
                Json.items(s.get("alternate_keys")).forEach(a -> keys.add(new Key(a.get("key").get("offset").asInt(), a.get("key").get("length").asInt())));
                stores.add(new Store(s.get("entity").asString(), Json.text(s.get("kind")), Json.text(s.get("organization")),
                        Json.text(s.get("layout")), Json.items(s.get("names")).stream().map(JsonNode::asString).toList(), users,
                        Json.text(s.get("sample")), keys));
            }
        }
        return stores;
    }

    /**
     * The store a scenario of a program names: by DD, file or table name or by entity, preferring a store the program
     * uses (names are reused across programs, M15).
     */
    static Optional<Store> store(String name, String program) {
        List<Store> named = stores().stream().filter(s -> s.names().contains(name) || s.entity().equals(name)
                || s.entity().equals("table " + name)).toList();
        List<Store> used = named.stream().filter(s -> s.users().contains(program)).toList();
        if (used.size() == 1) {
            return Optional.of(used.get(0));
        }
        return named.size() == 1 ? Optional.of(named.get(0)) : Optional.empty();
    }

    /** The table of a keyed file, if the data step made one. */
    static Optional<Table> table(Store s) {
        if (!"INDEXED".equals(s.organization())) {
            return Optional.empty();
        }
        return Database.TABLES.tables().stream().filter(t -> t.entity().equals(s.entity())).findFirst();
    }

    static synchronized Map<String, MapField> map(String map) {
        if (maps == null) {
            maps = new HashMap<>();
            for (JsonNode set : Json.items(Json.read(Env.methodData().resolve("screens.json")).get("mapsets"))) {
                for (JsonNode m : Json.items(set.get("maps"))) {
                    Map<String, MapField> fields = new LinkedHashMap<>();
                    for (JsonNode f : Json.items(m.get("fields"))) {
                        String n = Json.text(f.get("name"));
                        if (n != null) {
                            fields.putIfAbsent(n, new MapField(n, f.get("length").asInt(), Json.text(f.get("initial")), f.path("input").asBoolean(false),
                                    Json.items(f.get("attributes")).stream().anyMatch(a -> "FSET".equals(a.asString()))));
                        }
                    }
                    maps.put(m.get("map").asString(), fields);
                }
            }
        }
        return maps.getOrDefault(map, Map.of());
    }

    /** The first transaction the CSD defines for a program (EIBTRNID of a task started at the terminal). */
    static synchronized Optional<String> transactionOf(String program) {
        if (transactionOf == null) {
            transactionOf = new HashMap<>();
            Pattern def = Pattern.compile("DEFINE TRANSACTION\\((\\w+)\\)[\\s\\S]*?PROGRAM\\((\\w+)\\)");
            try (Stream<Path> s = Files.walk(Env.legacy().resolve("app"))) {
                for (Path p : s.filter(x -> x.getFileName().toString().toLowerCase().endsWith(".csd")).sorted().toList()) {
                    Matcher m = def.matcher(Files.readString(p, StandardCharsets.ISO_8859_1));
                    while (m.find()) {
                        transactionOf.putIfAbsent(m.group(2), m.group(1));
                    }
                }
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return Optional.ofNullable(transactionOf.get(program));
    }

    /** The files a batch program declares, from the plan of the references (every batch program is there). */
    static Optional<List<ReferenceCase.DdFile>> batchFiles(String program) {
        JsonNode p = Json.read(Env.references().resolve("plan.json")).get("programs").get(program);
        if (p == null) {
            return Optional.empty();
        }
        return Optional.of(Json.items(p.get("files")).stream().map(f -> new ReferenceCase.DdFile(f.get("dd").asString(),
                f.get("organization").asString(), Json.items(f.get("open_modes")).stream().map(JsonNode::asString).toList(),
                f.path("record_length").asInt(0), Json.text(f.get("entity")), Json.text(f.get("layout")))).toList());
    }
}
