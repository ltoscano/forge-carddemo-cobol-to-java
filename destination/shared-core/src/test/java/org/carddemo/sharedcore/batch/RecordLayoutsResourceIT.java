package org.carddemo.sharedcore.batch;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * {@code record-layouts.tsv} is {@code data/layouts.json} reduced: every record that is not a screen (source under
 * {@code cpy-bms/}), its length, and its elements in order with name, offset, length, kind, digits, scale, signed and
 * sign. The test reads {@code data/layouts.json} (METHOD_DATA_DIR in the test container) and compares; when they
 * differ it writes the expected resource to {@code target/record-layouts.tsv}, to be copied over the packaged one.
 */
class RecordLayoutsResourceIT {

    @Test
    void the_packaged_layouts_are_those_of_data_layouts_json() throws IOException {
        Path layouts = Path.of(System.getenv().getOrDefault("METHOD_DATA_DIR", "../../data"), "layouts.json");
        JsonNode records = JsonMapper.builder().build().readTree(Files.readString(layouts)).get("records");

        Map<String, List<String>> expected = new HashMap<>();
        StringBuilder file = new StringBuilder(header());
        for (Map.Entry<String, JsonNode> r : records.properties()) {
            if (r.getValue().get("source").asString().contains("/cpy-bms/")) {
                continue;
            }
            List<String> lines = new ArrayList<>();
            lines.add("R\t" + r.getKey() + "\t" + r.getValue().get("length").asInt());
            for (JsonNode e : r.getValue().get("elements")) {
                lines.add(String.join("\t", "E", e.get("name").asString(), e.get("offset").asString(), e.get("length").asString(),
                        e.get("kind").asString(), value(e, "digits"), value(e, "scale"), value(e, "signed"), value(e, "sign")));
            }
            expected.put(r.getKey(), lines);
        }
        Map<String, List<String>> packaged = packaged();
        if (!packaged.equals(expected)) {
            expected.keySet().stream().sorted().forEach(k -> expected.get(k).forEach(l -> file.append(l).append('\n')));
            Files.createDirectories(Path.of("target"));
            Files.writeString(Path.of("target/record-layouts.tsv"), file, StandardCharsets.UTF_8);
        }

        assertThat(packaged).as("record-layouts.tsv against data/layouts.json (expected written to target/record-layouts.tsv)")
                .isEqualTo(expected);
        assertThat(packaged).containsKeys("CVACT02Y:CARD-RECORD", "CVACT01Y:ACCOUNT-RECORD", "CBACT01C:VBRC-REC1");
    }

    private static String value(JsonNode e, String field) {
        JsonNode v = e.get(field);
        return v == null || v.isNull() ? "-" : v.asString();
    }

    private static Map<String, List<String>> packaged() throws IOException {
        Map<String, List<String>> out = new HashMap<>();
        try (InputStream in = RecordLayout.class.getResourceAsStream("record-layouts.tsv")) {
            List<String> current = null;
            for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                if (line.startsWith("R\t")) {
                    current = new ArrayList<>();
                    out.put(line.split("\t")[1], current);
                }
                current.add(line);
            }
        }
        return out;
    }

    private static String header() throws IOException {
        try (InputStream in = RecordLayout.class.getResourceAsStream("record-layouts.tsv")) {
            StringBuilder h = new StringBuilder();
            for (String line : new String(in.readAllBytes(), StandardCharsets.UTF_8).split("\n")) {
                if (line.startsWith("#")) {
                    h.append(line).append('\n');
                }
            }
            return h.toString();
        }
    }
}
