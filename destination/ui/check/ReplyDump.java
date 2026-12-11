package org.carddemo.paritytests;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.carddemo.sharedcore.program.Programs;
import org.carddemo.sharedcore.program.Reply;
import tools.jackson.databind.json.JsonMapper;

/**
 * Part (b) of destination/ui/check.sh: the replies the terminal is judged on. For every scenario of the programs named
 * on the command line that states a screen ({@code then.screen}), runs the translated program through the scenario
 * harness of the parity tests, exactly as {@code ScenariosParity} does, and writes what the program sent, in order, in
 * the shape of the HTTP API of the region ({@code destination/online/api.yaml}, MapSend and TextSend).
 *
 * <p>Not a test and not part of the parity-tests module: compiled by check.sh against that module's test classes (the
 * harness is package-private, hence the package), so that no file of the parity tests is changed. A program that is
 * not translated, or a scenario the harness cannot set up, is written with its reason and no sends.
 *
 * <p>Usage: {@code java ... org.carddemo.paritytests.ReplyDump <out.json> <PROGRAM>...}
 */
public final class ReplyDump {

    private ReplyDump() {
    }

    public static void main(String[] args) throws Exception {
        Path out = Path.of(args[0]);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (int i = 1; i < args.length; i++) {
            String program = args[i];
            Optional<?> translated = Programs.online(program);
            for (Scenario s : Scenario.all()) {
                if (!s.program().equals(program) || !s.then().has("screen")) {
                    continue;
                }
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("program", program);
                row.put("id", s.id());
                List<String> cannot = ScenarioHarness.cannotSetUp(s);
                if (translated.isEmpty()) {
                    row.put("status", "not-translated");
                } else if (!cannot.isEmpty()) {
                    row.put("status", "cannot-set-up");
                    row.put("reasons", cannot);
                } else {
                    Object p = translated.get();
                    ScenarioHarness.Outcome o = ScenarioHarness.run(s, x -> p, ScenarioHarness.Setup.FULL);
                    row.put("status", "run");
                    row.put("sends", o.reply() == null ? List.of() : sends(o.reply()));
                    if (o.abend() != null) {
                        row.put("abend", o.abend().code());
                    }
                }
                rows.add(row);
            }
        }
        Files.writeString(out, JsonMapper.shared().writerWithDefaultPrettyPrinter().writeValueAsString(rows));
        System.out.println("ReplyDump: " + rows.size() + " scenarios written to " + out);
        System.exit(0);   // the database container of the harness is stopped by its shutdown hook
    }

    /** The sends of a reply as the region puts them on the wire (RegionController: MapSend, TextSend). */
    static List<Map<String, Object>> sends(Reply reply) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Reply.Send send : reply.sends()) {
            Map<String, Object> m = new LinkedHashMap<>();
            if (send instanceof Reply.Screen sc) {
                m.put("type", "map");
                m.put("mapset", sc.mapset());
                m.put("map", sc.map());
                m.put("fields", new LinkedHashMap<>(sc.fields()));
                m.put("cursor", sc.cursor().orElse(null));
                m.put("options", sc.options().stream().sorted().toList());
            } else if (send instanceof Reply.Text t) {
                m.put("type", "text");
                m.put("text", t.text());
                m.put("options", t.options().stream().sorted().toList());
            }
            out.add(m);
        }
        return out;
    }
}
