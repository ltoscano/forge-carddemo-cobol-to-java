package org.carddemo.paritytests;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The folders of the method the tests read, mounted read-only by the {@code test} service of compose.yaml. A missing
 * folder fails the test that needs it: nothing is skipped.
 */
final class Env {

    private Env() {
    }

    /** {@code legacy/}: sources and sample data. */
    static Path legacy() {
        return dir("LEGACY_DIR");
    }

    /** {@code references/}: the recorded cases, their plan and the stubs. */
    static Path references() {
        return dir("REFERENCES_DIR");
    }

    /** {@code tests/}: the scenarios of the other model. */
    static Path scenarios() {
        return dir("SCENARIOS_DIR");
    }

    /** {@code data/}: record layouts and the screen inventory. */
    static Path methodData() {
        return dir("METHOD_DATA_DIR");
    }

    private static Path dir(String name) {
        String v = System.getenv(name);
        if (v == null || v.isBlank() || !Files.isDirectory(Path.of(v))) {
            throw new IllegalStateException(name + " is not set to a folder: run the tests with 'docker compose --profile test run --rm test ...'");
        }
        return Path.of(v);
    }
}
