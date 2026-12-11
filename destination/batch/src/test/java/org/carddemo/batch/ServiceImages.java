package org.carddemo.batch;

import org.testcontainers.utility.DockerImageName;

/**
 * Images of the external services for Testcontainers. They come from the environment, set by the {@code test}
 * service of compose.yaml from the same digest-pinned references the product uses (rules postgres and
 * base-images). A test run without them fails: there is no default image.
 */
final class ServiceImages {

    private ServiceImages() {
    }

    static DockerImageName postgres() {
        return DockerImageName.parse(digestOnly(required("POSTGRES_IMAGE"))).asCompatibleSubstituteFor("postgres");
    }

    /** The broker of InternalReaderIT: the queue JOBS (unit batch-internal-reader). */
    static DockerImageName artemis() {
        return DockerImageName.parse(digestOnly(required("ARTEMIS_IMAGE"))).asCompatibleSubstituteFor("apache/activemq-artemis");
    }

    /** The FTP server of ExternalEdgesIT (decision S15, EER1). */
    static DockerImageName ftp() {
        return DockerImageName.parse(digestOnly(required("FTP_IMAGE")));
    }

    /**
     * {@code name:tag@sha256:d} becomes {@code name@sha256:d}: Testcontainers does not parse a tag and a digest
     * together, and the digest alone names the same image. A reference without a digest is refused.
     */
    private static String digestOnly(String reference) {
        int at = reference.indexOf("@sha256:");
        if (at < 0) {
            throw new IllegalStateException("image reference without digest: " + reference);
        }
        String name = reference.substring(0, at);
        int colon = name.lastIndexOf(':');
        if (colon > name.lastIndexOf('/')) {
            name = name.substring(0, colon);
        }
        return name + reference.substring(at);
    }

    private static String required(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(name + " is not set: run the tests with 'docker compose --profile test run --rm test'");
        }
        return value;
    }
}
