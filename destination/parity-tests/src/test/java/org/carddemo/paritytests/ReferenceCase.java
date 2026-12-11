package org.carddemo.paritytests;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;
import tools.jackson.databind.JsonNode;

/**
 * One recorded case of {@code references/cases/<PROGRAM>/<case>/}: what the program was given ({@code case.json}),
 * what it did ({@code result.json}, {@code sysout.txt}, {@code outputs/}), and the files the program declares
 * ({@code references/plan.json}). Read at run time; nothing here is an expected value of its own.
 */
record ReferenceCase(String name, String program, Path dir, JsonNode spec, JsonNode result, List<DdFile> files) {

    /** A file the program declares, as the plan of the references found it. */
    record DdFile(String dd, String organization, List<String> openModes, int recordLength, String entity, String layout) {
    }

    /** A byte range of every record that may differ between two runs of the reference (result.json, "volatile"). */
    record Range(int offset, int length) {
    }

    static List<ReferenceCase> all() {
        Path cases = Env.references().resolve("cases");
        JsonNode plan = Json.read(Env.references().resolve("plan.json")).get("programs");
        try (Stream<Path> s = Files.list(cases)) {
            List<ReferenceCase> out = new ArrayList<>();
            for (Path prog : s.filter(Files::isDirectory).sorted().toList()) {
                try (Stream<Path> c = Files.list(prog)) {
                    for (Path dir : c.filter(d -> Files.isRegularFile(d.resolve("case.json"))).sorted().toList()) {
                        out.add(of(dir, plan));
                    }
                }
            }
            if (out.isEmpty()) {
                throw new IllegalStateException("no reference case under " + cases);
            }
            return out;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    static ReferenceCase named(String name) {
        return all().stream().filter(c -> c.name().equals(name)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("no reference case " + name));
    }

    private static ReferenceCase of(Path dir, JsonNode plan) {
        JsonNode spec = Json.read(dir.resolve("case.json"));
        JsonNode result = Json.read(dir.resolve("result.json"));
        String program = spec.get("program").asString();
        JsonNode p = plan.get(program);
        if (p == null) {
            throw new IllegalStateException(program + " is not in references/plan.json");
        }
        List<DdFile> files = Json.items(p.get("files")).stream().map(f -> new DdFile(f.get("dd").asString(),
                f.get("organization").asString(), Json.items(f.get("open_modes")).stream().map(JsonNode::asString).toList(),
                f.path("record_length").asInt(0), Json.text(f.get("entity")), Json.text(f.get("layout")))).toList();
        return new ReferenceCase(program + "/" + dir.getFileName(), program, dir, spec, result, files);
    }

    /** The PARM of the job step, for a program that receives it. */
    Optional<String> parm() {
        return Optional.ofNullable(Json.text(spec.get("parm")));
    }

    /** COB_CURRENT_DATE of the run ({@code yyyy/MM/dd HH:mm:ss}), when the case fixed the clock. */
    Optional<String> clock() {
        return Optional.ofNullable(Json.text(spec.path("env").get("COB_CURRENT_DATE")));
    }

    Optional<Path> sysin() {
        return Optional.ofNullable(Json.text(spec.get("stdin"))).map(dir::resolve);
    }

    int recordedExit() {
        return result.get("exit").asInt();
    }

    /** The job log as recorded, one entry per line, characters as the reference runtime wrote the bytes (ISO-8859-1). */
    List<String> recordedLog() {
        try {
            String s = new String(Files.readAllBytes(dir.resolve("sysout.txt")), StandardCharsets.ISO_8859_1);
            if (s.isEmpty()) {
                return List.of();
            }
            List<String> lines = new ArrayList<>(Arrays.asList(s.split("\n", -1)));
            if (lines.get(lines.size() - 1).isEmpty()) {
                lines.remove(lines.size() - 1);
            }
            return lines;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** The input of a DD as the recording started from it (legacy bytes), or empty: the dataset did not exist. */
    Optional<Path> input(String dd) {
        JsonNode in = spec.path("inputs").get(dd);
        if (in == null || in.isNull()) {
            return Optional.empty();
        }
        if (in.has("legacy")) {
            return Optional.of(Env.legacy().resolve(in.get("legacy").asString()));
        }
        if (in.has("case")) {
            return Optional.of(Env.references().resolve("cases").resolve(in.get("case").asString()).resolve("outputs")
                    .resolve(in.get("output").asString()));
        }
        if (in.has("file")) {
            return Optional.of(dir.resolve(in.get("file").asString()));
        }
        // any other form ({"empty": true}) is an empty dataset that exists, as reference.py (resolve_input) gives it
        return Optional.of(empty());
    }

    private static Path empty() {
        try {
            Path p = Files.createTempFile("empty-", ".dat");
            p.toFile().deleteOnExit();
            return p;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** The datasets that existed after the run, as recorded, with their attributes. */
    Map<String, JsonNode> recordedOutputs() {
        return Json.fields(result.get("outputs"));
    }

    Path recordedOutput(String dd) {
        return dir.resolve("outputs").resolve(dd);
    }

    boolean asIs(String dd) {
        return spec.path("as_is").has(dd);
    }

    List<Range> volatileRanges(String dd) {
        return Json.items(result.path("volatile").get(dd)).stream()
                .map(v -> new Range(v.get("offset").asInt(), v.get("length").asInt())).toList();
    }

    DdFile file(String dd) {
        return files.stream().filter(f -> f.dd().equals(dd)).findFirst()
                .orElseThrow(() -> new IllegalStateException(name + ": " + dd + " is not a file of " + program + " in the plan"));
    }

    @Override
    public String toString() {
        return name;
    }
}
