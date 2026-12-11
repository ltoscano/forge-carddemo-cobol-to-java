package org.carddemo.paritytests;

import org.testcontainers.utility.DockerImageName;

/** The PostgreSQL image of the product, from the environment of the {@code test} service (same rule as the loader's tests). */
final class ServiceImages {

    private ServiceImages() {
    }

    static DockerImageName postgres() {
        String reference = System.getenv("POSTGRES_IMAGE");
        if (reference == null || reference.isBlank()) {
            throw new IllegalStateException("POSTGRES_IMAGE is not set: run the tests with 'docker compose --profile test run --rm test'");
        }
        int at = reference.indexOf("@sha256:");
        if (at < 0) {
            throw new IllegalStateException("image reference without digest: " + reference);
        }
        String name = reference.substring(0, at);
        int colon = name.lastIndexOf(':');
        if (colon > name.lastIndexOf('/')) {
            name = name.substring(0, colon);
        }
        return DockerImageName.parse(name + reference.substring(at)).asCompatibleSubstituteFor("postgres");
    }
}
