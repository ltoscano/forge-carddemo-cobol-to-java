package org.carddemo.paritytests;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import tools.jackson.databind.JsonNode;

/**
 * One scenario of {@code tests/scenarios/<PROGRAM>/scenarios.json}, written by the other model from the source and
 * checked by {@code scenarios.py check}: {@code given}, {@code when}, {@code then}. Its name carries the label
 * {@code not verified by execution}: a scenario is a reading of the source, not a recording.
 */
record Scenario(String program, String id, JsonNode json) {

    static final String LABEL = "not verified by execution";

    private static List<Scenario> cache;

    /** Every scenario, read once per test run (the files do not change while the tests run). */
    static synchronized List<Scenario> all() {
        if (cache == null) {
            cache = read();
        }
        return cache;
    }

    private static List<Scenario> read() {
        Path dir = Env.scenarios().resolve("scenarios");
        List<Scenario> out = new ArrayList<>();
        try (Stream<Path> s = Files.list(dir)) {
            for (Path p : s.filter(x -> Files.isRegularFile(x.resolve("scenarios.json"))).sorted().toList()) {
                JsonNode j = Json.read(p.resolve("scenarios.json"));
                for (JsonNode sc : Json.items(j.get("scenarios"))) {
                    out.add(new Scenario(p.getFileName().toString(), sc.get("id").asString(), sc));
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        if (out.isEmpty()) {
            throw new IllegalStateException("no scenario under " + dir);
        }
        return out;
    }

    static Optional<Scenario> find(String program, String id) {
        return all().stream().filter(s -> s.program().equals(program) && s.id().equals(id)).findFirst();
    }

    static Scenario named(String program, String id) {
        return all().stream().filter(s -> s.program().equals(program) && s.id().equals(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("no scenario " + program + "/" + id));
    }

    JsonNode given() {
        return json.path("given");
    }

    JsonNode when() {
        return json.path("when");
    }

    JsonNode then() {
        return json.path("then");
    }

    /** A batch program (when: run). */
    boolean batch() {
        return when().has("run");
    }

    @Override
    public String toString() {
        return program + "/" + id + " (" + LABEL + ")";
    }
}
