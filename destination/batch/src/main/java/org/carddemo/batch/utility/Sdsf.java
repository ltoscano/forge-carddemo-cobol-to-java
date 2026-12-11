package org.carddemo.batch.utility;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * SDSF in batch with the one statement the jobs give it in ISFIN: the MVS command {@code /F region,'command'}
 * (MODIFY), which hands an operator command to a CICS region ({@code legacy/app/jcl/CARDFILE.jcl:25-27, 121-123},
 * {@code CUSTFILE.jcl:25-26, 79-80}, {@code TRANFILE.jcl:25-27, 119-121}). The destination has one region, the
 * online service: each command goes to its operator API, {@code POST <region>/api/operator/commands} with
 * {@code {"command": "..."}} ({@code destination/online/api.yaml}, unit online-gateway), which takes
 * {@code CEMT SET FIL(name) CLO|OPE} and refuses anything else (decision S5). The region name of the card is written
 * in the job log, not checked.
 *
 * <p>Every card is sent, in order, whatever happened to the one before (SDSF does not stop at a command a region
 * refuses). Return code: 0 when every command was carried out; 8 when the region refused one, could not be reached
 * or is not configured; 12 when a card is not a {@code /F region,'command'} (decision DJ4). The job log gets each
 * card and what the region answered.
 */
final class Sdsf implements Utility {

    private static final Pattern MODIFY = Pattern.compile("\\s*/F\\s+([A-Z0-9@#$]{1,8})\\s*,\\s*'(.*)'\\s*", Pattern.CASE_INSENSITIVE);
    static final int REFUSED = 8;
    static final int NOT_UNDERSTOOD = 12;

    private final Optional<URI> region;

    Sdsf(Optional<URI> region) {
        this.region = region;
    }

    @Override
    public int run(UtilityStep step) {
        int rc = 0;
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        for (String card : step.cards("ISFIN")) {
            if (card.isBlank()) {
                continue;
            }
            step.log().line(card.strip());
            Matcher m = MODIFY.matcher(card);
            if (!m.matches()) {
                step.log().line("ERROR: not a /F region,'command' statement: not understood by this SDSF");
                rc = Math.max(rc, NOT_UNDERSTOOD);
                continue;
            }
            if (region.isEmpty()) {
                step.log().line("ERROR: no online region is configured (carddemo.batch.online.url): command not sent");
                rc = Math.max(rc, REFUSED);
                continue;
            }
            rc = Math.max(rc, send(client, m.group(1), m.group(2), step));
        }
        return rc;
    }

    private int send(HttpClient client, String regionName, String command, UtilityStep step) {
        URI uri = URI.create(region.get().toString().replaceAll("/+$", "") + "/api/operator/commands");
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"command\":" + json(command) + "}", StandardCharsets.UTF_8))
                .build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (response.statusCode() == 200) {
                step.log().line(regionName + ": " + response.body());
                return 0;
            }
            step.log().line("ERROR: " + regionName + " refused the command (HTTP " + response.statusCode() + "): " + response.body());
            return REFUSED;
        } catch (IOException e) {
            step.log().line("ERROR: " + regionName + " could not be reached at " + uri + ": " + e);
            return REFUSED;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            step.log().line("ERROR: interrupted while sending to " + regionName);
            return REFUSED;
        }
    }

    /** A JSON string literal. */
    static String json(String s) {
        StringBuilder b = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> b.append("\\\"");
                case '\\' -> b.append("\\\\");
                default -> {
                    if (c < 0x20) {
                        b.append(String.format("\\u%04x", (int) c));
                    } else {
                        b.append(c);
                    }
                }
            }
        }
        return b.append('"').toString();
    }
}
