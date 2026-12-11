package org.carddemo.sharedcore.online;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.carddemo.sharedcore.online.SymbolicMaps.MapField;
import org.carddemo.sharedcore.online.SymbolicMaps.MapLayout;
import org.junit.jupiter.api.Test;

/**
 * The layouts of {@link SymbolicMaps}, generated from {@code data/screens.json}, checked against the legacy itself: every
 * copybook under {@code legacy/app/**}{@code /cpy-bms/} (the order of the I fields, their pictures, the pictures of the O
 * fields) and the DFHMSD statement of every map set (CTRL). An integration test because it reads the legacy tree, which
 * the test service mounts at {@code $LEGACY_DIR} and the image build does not have; a missing tree fails, it is not
 * skipped.
 */
class SymbolicMapsIT {

    private static final Pattern LEVEL_01 = Pattern.compile("^\\s*01\\s+([A-Z0-9-]+?)(\\s+REDEFINES\\s+\\S+?)?\\.?\\s*$");
    private static final Pattern LEVEL_02 = Pattern.compile("^\\s*02\\s+([A-Z0-9-]+)\\s+(?:COMP\\s+)?PIC(?:TURE)?\\s+(\\S+?)\\.?\\s*$");

    @Test
    void every_map_matches_its_copybook_and_its_map_set() throws IOException {
        Path legacy = Path.of(Optional.ofNullable(System.getenv("LEGACY_DIR")).orElseThrow(
                () -> new IllegalStateException("LEGACY_DIR is not set: run in the test service of compose.yaml")));
        Map<String, List<String[]>> records = new LinkedHashMap<>();
        try (Stream<Path> files = Files.walk(legacy.resolve("app"))) {
            for (Path p : files.filter(f -> f.getParent().getFileName().toString().equals("cpy-bms")
                    && f.getFileName().toString().toUpperCase().endsWith(".CPY")).toList()) {
                records.putAll(records(p));
            }
        }
        assertThat(SymbolicMaps.all()).hasSize(21);
        int checked = 0;
        for (MapLayout m : SymbolicMaps.all().values()) {
            List<String[]> in = records.get(m.map() + "I");
            List<String[]> out = records.get(m.map() + "O");
            assertThat(in).as("copybook record %sI", m.map()).isNotNull();
            assertThat(out).as("copybook record %sO", m.map()).isNotNull();
            List<String[]> inFields = in.stream().filter(f -> f[0].endsWith("I")).toList();
            List<String[]> outFields = out.stream().filter(f -> f[0].endsWith("O")).toList();
            assertThat(inFields.stream().map(f -> f[0].substring(0, f[0].length() - 1)).toList()).as(m.map())
                    .isEqualTo(m.fields().stream().map(MapField::name).toList());
            for (int i = 0; i < m.fields().size(); i++) {
                MapField f = m.fields().get(i);
                String picIn = inFields.get(i)[1];
                String picOut = outFields.get(i)[1];
                assertThat(picIn).as("%s %sI", m.map(), f.name()).isEqualTo(f.picin().orElse("X(" + f.length() + ")"));
                assertThat(picOut).as("%s %sO", m.map(), f.name()).isEqualTo(f.picout().orElse("X(" + f.length() + ")"));
                checked++;
            }
            assertThat(ctrl(legacy, m.mapsetSource())).as("CTRL of map set %s", m.mapset()).isEqualTo(m.ctrl());
        }
        assertThat(checked).isEqualTo(585);
    }

    /** The 01 records of a copybook and their 02 fields with a picture, in order. */
    private static Map<String, List<String[]>> records(Path copybook) throws IOException {
        Map<String, List<String[]>> out = new LinkedHashMap<>();
        List<String[]> current = null;
        for (String raw : Files.readAllLines(copybook, StandardCharsets.ISO_8859_1)) {
            String line = raw.length() > 6 ? raw.substring(6, Math.min(raw.length(), 72)) : "";
            if (line.startsWith("*")) {
                continue;
            }
            Matcher m1 = LEVEL_01.matcher(line);
            if (m1.matches()) {
                current = new ArrayList<>();
                out.put(m1.group(1), current);
                continue;
            }
            Matcher m2 = LEVEL_02.matcher(line);
            if (m2.matches() && current != null && !m2.group(1).equals("FILLER")) {
                current.add(new String[] {m2.group(1), m2.group(2)});
            }
        }
        return out;
    }

    /** The CTRL options of the DFHMSD statement of a map set, read from {@code <file>:<line>} (continuations joined). */
    private static java.util.Set<String> ctrl(Path legacy, String source) throws IOException {
        int colon = source.lastIndexOf(':');
        List<String> lines = Files.readAllLines(legacy.resolve(source.substring(0, colon)), StandardCharsets.ISO_8859_1);
        int at = Integer.parseInt(source.substring(colon + 1)) - 1;
        StringBuilder stmt = new StringBuilder();
        for (int i = at; i < lines.size(); i++) {
            String l = lines.get(i);
            String body = l.length() > 71 ? l.substring(0, 71) : l;
            stmt.append(body.strip()).append(' ');
            if (l.length() < 72 || l.charAt(71) == ' ') {
                break;
            }
        }
        assertThat(stmt.toString()).as(source).contains("DFHMSD");
        Matcher m = Pattern.compile("CTRL=\\(([^)]*)\\)").matcher(stmt);
        return m.find() ? java.util.Set.of(m.group(1).split(",")) : java.util.Set.of();
    }
}
