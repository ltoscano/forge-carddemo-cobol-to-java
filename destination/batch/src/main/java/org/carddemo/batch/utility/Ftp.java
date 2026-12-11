package org.carddemo.batch.utility;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;
import org.apache.commons.net.ftp.FTPReply;
import org.carddemo.batch.jcl.Dd;
import org.carddemo.batch.jcl.Jobs;
import org.carddemo.sharedcore.codec.CodePage;

/**
 * The FTP client in batch ({@code EXEC PGM=FTP}, {@code legacy/app/jcl/FTPJCL.JCL:30-41}), with the input the job
 * writes in SYSIN: the server, the user, the password, then the subcommands {@code ASCII}, {@code pwd}, {@code dir},
 * {@code cd folder}, {@code PUT 'dataset' name} and {@code QUIT}; any other subcommand is not understood.
 *
 * <ul>
 *   <li>The server, user and password of the job are those of the legacy site: the transfer goes to the
 *       {@link FtpEndpoint} of the configuration (decision S15). The password is never written to the job log.</li>
 *   <li>The data connection is passive (decision EE2): the client opens it, as through any firewall.</li>
 *   <li>{@code PUT 'dataset' name} sends a catalogued sequential dataset under the name given, in the folder of the
 *       last {@code cd}. In ASCII mode each fixed-length record, code page 037, is one line of ISO-8859-1 text ended by
 *       CR LF (RFC 959, 3.1.1.1), its trailing blanks kept; the record length is the catalog's
 *       ({@link Jobs#attributes}). Binary mode is not used by the job, so not written.</li>
 *   <li>The step's success or failure is kept (decision S15): the first subcommand that fails (a reply of the
 *       server that is not a success, a dataset not found, a connection lost, no endpoint configured, a subcommand not
 *       understood) ends the step with return code 8 and the later subcommands are not run, as the client does when
 *       told to exit on an error (decision EE4); otherwise return code 0.</li>
 * </ul>
 */
final class Ftp implements Utility {

    static final int FAILED = 8;

    private static final Pattern PUT = Pattern.compile("(?i)PUT\\s+'([^']+)'\\s+(\\S+)");

    private final Optional<FtpEndpoint> endpoint;

    Ftp(Optional<FtpEndpoint> endpoint) {
        this.endpoint = endpoint;
    }

    @Override
    public int run(UtilityStep step) {
        List<String> cards = step.cards("SYSIN").stream().map(String::strip).filter(c -> !c.isEmpty()).toList();
        if (cards.size() < 3) {
            return fail(step, "the input must start with the server, the user and the password");
        }
        step.log().line("SERVER OF THE JOB " + cards.get(0) + ", USER " + cards.get(1) + " (PASSWORD NOT SHOWN)");
        if (endpoint.isEmpty()) {
            return fail(step, "no FTP endpoint configured (carddemo.batch.ftp.host)");
        }
        FtpEndpoint e = endpoint.get();
        step.log().line("CONNECTING TO THE CONFIGURED ENDPOINT " + e);
        FTPClient client = new FTPClient();
        try {
            client.connect(e.host(), e.port());
            reply(step, client);
            if (!FTPReply.isPositiveCompletion(client.getReplyCode())) {
                return fail(step, "connection refused");
            }
            boolean in = client.login(e.user(), e.password());
            reply(step, client);
            if (!in) {
                return fail(step, "login refused");
            }
            client.enterLocalPassiveMode();
            for (String card : cards.subList(3, cards.size())) {
                step.log().line(">>> " + card);
                Optional<String> error = subcommand(step, client, card);
                if (error.isPresent()) {
                    return fail(step, error.get());
                }
                if (card.equalsIgnoreCase("QUIT")) {
                    break;
                }
            }
            return 0;
        } catch (IOException x) {
            return fail(step, "connection lost: " + x.getMessage());
        } finally {
            if (client.isConnected()) {
                try {
                    client.disconnect();
                } catch (IOException ignored) {
                    // the step's result is already decided
                }
            }
        }
    }

    /** Runs one subcommand; the reason it failed, or empty. */
    private Optional<String> subcommand(UtilityStep step, FTPClient client, String card) throws IOException {
        String verb = card.split("\\s+")[0].toUpperCase(Locale.ROOT);
        String argument = card.substring(verb.length()).strip();
        boolean ok;
        switch (verb) {
            case "ASCII" -> ok = client.setFileType(FTP.ASCII_FILE_TYPE);
            case "PWD" -> ok = client.printWorkingDirectory() != null;
            case "DIR" -> {
                FTPFile[] files = client.listFiles();
                ok = FTPReply.isPositiveCompletion(client.getReplyCode());
                for (FTPFile f : files) {
                    step.log().line(f.getRawListing());
                }
            }
            case "CD" -> ok = client.changeWorkingDirectory(argument);
            case "PUT" -> {
                Matcher m = PUT.matcher(card);
                if (!m.matches()) {
                    return Optional.of("PUT not understood: only PUT 'dataset' name is: " + card);
                }
                Optional<byte[]> text = ascii(step, m.group(1));
                if (text.isEmpty()) {
                    return Optional.of("data set " + m.group(1) + " cannot be sent");
                }
                ok = client.storeFile(m.group(2), new ByteArrayInputStream(text.get()));
            }
            case "QUIT" -> ok = client.logout();
            default -> {
                return Optional.of("subcommand not understood: " + card);
            }
        }
        reply(step, client);
        return ok ? Optional.empty() : Optional.of(verb + " failed: " + client.getReplyString().strip());
    }

    /**
     * The dataset as the text an ASCII transfer sends: one line per record, ended by a line feed that the client
     * sends as CR LF; empty, with a line in the job log, when it cannot be read so.
     */
    private Optional<byte[]> ascii(UtilityStep step, String dsn) throws IOException {
        Path file = step.catalog().file(dsn);
        if (step.catalog().table(dsn).isPresent() || !Files.isRegularFile(file)) {
            step.log().line("ERROR: DATA SET " + dsn + " NOT FOUND");
            return Optional.empty();
        }
        Optional<Dd.DataSet> attributes = Jobs.attributes(dsn);
        if (attributes.isEmpty() || !attributes.get().recfm().toUpperCase(Locale.ROOT).startsWith("F")) {
            step.log().line("ERROR: NO FIXED RECORD LENGTH KNOWN FOR " + dsn);
            return Optional.empty();
        }
        byte[] data = Files.readAllBytes(file);
        int n = attributes.get().lrecl();
        if (data.length % n != 0) {
            step.log().line("ERROR: " + dsn + " HAS " + data.length + " BYTES, NOT A WHOLE NUMBER OF RECORDS OF " + n);
            return Optional.empty();
        }
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < data.length; i += n) {
            text.append(CodePage.CP037.decode(java.util.Arrays.copyOfRange(data, i, i + n))).append('\n');
        }
        step.log().line("SENDING " + dsn + ": " + data.length / n + " RECORDS OF " + n);
        return Optional.of(text.toString().getBytes(StandardCharsets.ISO_8859_1));
    }

    private static void reply(UtilityStep step, FTPClient client) {
        String r = client.getReplyString();
        if (r != null) {
            r.lines().forEach(step.log()::line);
        }
    }

    private static int fail(UtilityStep step, String message) {
        step.log().line("ERROR: " + message);
        step.log().line("FTP ENDED WITH RETURN CODE " + FAILED);
        return FAILED;
    }
}
