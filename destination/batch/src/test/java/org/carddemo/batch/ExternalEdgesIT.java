package org.carddemo.batch;

import static org.assertj.core.api.Assertions.assertThat;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.InspectContainerResponse;
import com.github.dockerjava.api.model.ContainerNetwork;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.carddemo.batch.dataset.Catalog;
import org.carddemo.batch.jcl.Jobs;
import org.carddemo.batch.jcl.Step;
import org.carddemo.batch.runner.JobResult;
import org.carddemo.batch.runner.StepResult;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.testing.ProductDatabase;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestWatcher;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.Container.ExecResult;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;

/**
 * The external edges of the jobs (decision S15): the FTP PUT of FTPJCLS against a real FTP server, and the PDF of
 * the statements written by TXT2PDF1, both launched as Spring Batch jobs on the real database of the product.
 *
 * <p>Oracle (issue #45): the jobs, {@code legacy/app/jcl/FTPJCL.JCL:36-41} (ASCII mode, {@code cd /ftpfolder},
 * PUT of {@code AWS.M2.CARDEMO.FTP.TEST} as {@code welcome.txt}) and {@code legacy/app/jcl/TXT2PDF1.JCL:33-39} (the
 * statements {@code AWS.M2.CARDDEMO.STATEMNT.PS} into {@code AWS.M2.CARDDEMO.STATEMNT.PS.PDF}), and S15 (the step's
 * success or failure kept; the PDF's text equal to the statement file's). The records given to the jobs are written
 * by this test; what is expected is computed from them and from those lines, never by the code under test.
 *
 * <p>The FTP server is the pinned image {@code FTP_IMAGE} of the {@code test} service of compose.yaml. It is put on
 * the network of the container this test runs in, so that both its control port and its passive data ports are
 * reached at its own address, with no port published on the host (several working copies run their tests at the
 * same time); vsftpd announces that address in its passive replies ({@code PUBLIC_IP}, resolved by vsftpd since the
 * image sets {@code pasv_addr_resolve=YES}).
 */
@SpringBootTest
class ExternalEdgesIT {

    static final CodePage EBCDIC = CodePage.CP037;
    static final Path DATASETS = JobRunnerIT.temporaryFolder("edges");

    /** The user and password of the job ({@code FTPJCL.JCL:34-35}), given to the server of the test. */
    static final String FTP_USER = "carddemousr";
    static final String FTP_PASSWORD = "ftpdemo1";
    static final String HOME = "/home/" + FTP_USER;
    /** {@code cd /ftpfolder} ({@code FTPJCL.JCL:39}): the user's root is its home (chroot of the image). */
    static final String FOLDER = HOME + "/ftpfolder";
    static final String FTP_HOSTNAME = "ftp-server";

    static GenericContainer<?> ftp;
    static String ftpAddress;

    @TestConfiguration
    static class Database {

        @Bean
        DataSource dataSource() {
            return ProductDatabase.dataSource();
        }
    }

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        startFtpServer();
        registry.add("carddemo.batch.datasets", DATASETS::toString);
        registry.add("carddemo.batch.spool", () -> DATASETS.resolve(".spool").toString());
        registry.add("carddemo.batch.ftp.host", () -> ftpAddress);
        registry.add("carddemo.batch.ftp.port", () -> "21");
        registry.add("carddemo.batch.ftp.user", () -> FTP_USER);
        registry.add("carddemo.batch.ftp.password", () -> FTP_PASSWORD);
    }

    @AfterAll
    static void stopFtpServer() {
        if (ftp != null) {
            ftp.stop();
        }
    }

    @Autowired
    BatchJobs batchJobs;

    @Autowired
    Catalog catalog;

    @BeforeEach
    void emptyFolderAndDatasets() throws Exception {
        exec("rm", "-rf", FOLDER);
        exec("mkdir", FOLDER);
        exec("chown", FTP_USER + ":" + FTP_USER, FOLDER);
        Files.deleteIfExists(catalog.file("AWS.M2.CARDEMO.FTP.TEST"));
        Files.deleteIfExists(catalog.file("AWS.M2.CARDDEMO.STATEMNT.PS"));
        Files.deleteIfExists(catalog.file("AWS.M2.CARDDEMO.STATEMNT.PS.PDF"));
    }

    // ------------------------------------------------------------------------------------------------------- FTPJCLS

    /** The lines of the dataset sent: blanks inside and at the end, as fixed-length records have them. */
    static final List<String> FTP_LINES = List.of("WELCOME TO CARDDEMO", "  TWO LEADING BLANKS, TRAILING ONES  ",
            "0123456789 $-*.,/");

    /**
     * FTPJCLS sends {@code AWS.M2.CARDEMO.FTP.TEST} as {@code welcome.txt} into {@code /ftpfolder}
     * ({@code FTPJCL.JCL:39-40}), in ASCII mode ({@code :36}): every record of 80 bytes arrives as one line of text,
     * blanks kept, ended by CR LF (RFC 959, 3.1.1.1: the end of line of an ASCII transfer; vsftpd stores the bytes
     * received, as the image does not set {@code ascii_upload_enable}). The step ends with return code 0, the job too.
     */
    @Test
    void ftpjcls_puts_the_dataset_in_ascii_as_welcome_txt_in_ftpfolder() throws Exception {
        Files.write(catalog.file("AWS.M2.CARDEMO.FTP.TEST"), records(FTP_LINES, 80));

        JobExecution execution = batchJobs.launch("FTPJCLS");
        JobResult result = batchJobs.result(execution.getId());

        assertThat(execution.getStatus()).isEqualTo(BatchStatus.COMPLETED);
        assertThat(execution.getExitStatus().getExitCode()).isEqualTo("CC 0000");
        assertThat(result.step("STEP1").exitCode()).isEqualTo("CC 0000");
        StringBuilder expected = new StringBuilder();
        FTP_LINES.forEach(l -> expected.append(String.format("%-80s", l)).append("\r\n"));
        assertThat(received("welcome.txt")).isEqualTo(expected.toString().getBytes(StandardCharsets.US_ASCII));
        assertThat(list(FOLDER)).containsExactly("welcome.txt");
    }

    /** A PUT the server refuses (the folder is not writable) fails the step (S15): its return code is not 0. */
    @Test
    void a_refused_put_fails_the_step() throws Exception {
        Files.write(catalog.file("AWS.M2.CARDEMO.FTP.TEST"), records(FTP_LINES, 80));
        exec("chmod", "555", FOLDER);

        JobExecution execution = batchJobs.launch("FTPJCLS");
        StepResult step = batchJobs.result(execution.getId()).step("STEP1");

        assertThat(step.status()).isEqualTo(StepResult.Status.RAN);
        assertThat(step.returnCode()).isGreaterThan(0);
        assertThat(execution.getExitStatus().getExitCode()).isNotEqualTo("CC 0000");
        assertThat(list(FOLDER)).isEmpty();
    }

    /** A PUT of a dataset that is not catalogued fails the step too, and nothing arrives. */
    @Test
    void a_put_of_a_dataset_not_catalogued_fails_the_step() throws Exception {
        JobExecution execution = batchJobs.launch("FTPJCLS");
        StepResult step = batchJobs.result(execution.getId()).step("STEP1");

        assertThat(step.status()).isEqualTo(StepResult.Status.RAN);
        assertThat(step.returnCode()).isGreaterThan(0);
        assertThat(list(FOLDER)).isEmpty();
    }

    // ------------------------------------------------------------------------------------------------------ TXT2PDF1

    /**
     * A statement file as CBSTM03A writes it, 80-byte records: the literal lines of its statement
     * ({@code legacy/app/cbl/CBSTM03A.CBL:86-89} ST-LINE0, {@code :101-102} ST-LINE5, {@code :103-106} ST-LINE6,
     * {@code :107-110} ST-LINE7 with an account id, {@code :122-125} ST-LINE11, {@code :128-131} ST-LINE13,
     * {@code :143-146} ST-LINE15) and a blank record; 70 records, more than one page of the layout of {@code Tso}.
     */
    static List<String> statement() {
        List<String> lines = new java.util.ArrayList<>();
        for (int i = 0; i < 5; i++) {
            lines.add("*".repeat(31) + "START OF STATEMENT" + "*".repeat(31));
            lines.add("-".repeat(80));
            lines.add(" ".repeat(33) + "Basic Details " + " ".repeat(33));
            lines.add("Account ID         :" + "0000000000" + i + " ".repeat(49));
            lines.add("");
            lines.add(" ".repeat(30) + "TRANSACTION SUMMARY " + " ".repeat(30));
            lines.add(String.format("%-16s%-51s%13s", "Tran ID", "Tran Details", "  Tran Amount"));
            for (int k = 0; k < 6; k++) {
                lines.add(String.format("%016d %-49s $%12s", i * 10 + k, "PURCHASE AT STORE " + k, "-1,234.5" + k));
            }
            lines.add("*".repeat(32) + "END OF STATEMENT" + "*".repeat(32));
        }
        return lines;
    }

    /**
     * TXT2PDF1 converts {@code AWS.M2.CARDDEMO.STATEMNT.PS} (INDD, {@code TXT2PDF1.JCL:33}) into the PDF dataset
     * {@code AWS.M2.CARDDEMO.STATEMNT.PS.PDF} ({@code :39}): the step ends with return code 0, the dataset is a PDF,
     * and its text is the text of the statement file, line by line (S15). The text is compared with each line's
     * trailing blanks dropped and blank lines left out: a PDF keeps no trailing blanks, and where a blank line falls
     * is layout, whose parity is unresolved (S15).
     */
    @Test
    void txt2pdf1_writes_the_statements_as_a_pdf_whose_text_is_the_statement_file() throws Exception {
        List<String> statement = statement();
        Files.write(catalog.file("AWS.M2.CARDDEMO.STATEMNT.PS"), records(statement, 80));

        JobExecution execution = batchJobs.launch("TXT2PDF1");
        JobResult result = batchJobs.result(execution.getId());

        assertThat(execution.getStatus()).isEqualTo(BatchStatus.COMPLETED);
        assertThat(result.step("TXT2PDF").exitCode()).isEqualTo("CC 0000");
        Path pdf = catalog.file("AWS.M2.CARDDEMO.STATEMNT.PS.PDF");
        byte[] bytes = Files.readAllBytes(pdf);
        assertThat(new String(bytes, 0, 5, StandardCharsets.US_ASCII)).isEqualTo("%PDF-");
        try (PDDocument document = Loader.loadPDF(bytes)) {
            String text = new PDFTextStripper().getText(document);
            assertThat(normalized(text.lines().toList())).containsExactlyElementsOf(normalized(statement));
        }
    }

    /** The statement file missing, INDD (DISP=SHR, {@code TXT2PDF1.JCL:33}) cannot be allocated: JCL error. */
    @Test
    void txt2pdf1_without_the_statement_file_is_a_jcl_error() throws IOException {
        JobExecution execution = batchJobs.launch("TXT2PDF1");

        assertThat(batchJobs.result(execution.getId()).step("TXT2PDF").exitCode()).isEqualTo("JCL ERROR");
        assertThat(execution.getStatus()).isEqualTo(BatchStatus.FAILED);
        assertThat(Files.exists(catalog.file("AWS.M2.CARDDEMO.STATEMNT.PS.PDF"))).isFalse();
    }

    /** The two jobs, with the steps and programs of their JCL. */
    @Test
    void the_jobs_are_defined_as_their_jcl() {
        assertThat(Jobs.named("FTPJCLS").orElseThrow().steps()).extracting(Step::qualifiedName, Step::program)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("STEP1", "FTP"));         // FTPJCL.JCL:1, :30
        assertThat(Jobs.named("TXT2PDF1").orElseThrow().steps()).extracting(Step::qualifiedName, Step::program)
                .containsExactly(org.assertj.core.groups.Tuple.tuple("TXT2PDF", "IKJEFT1B"));  // TXT2PDF1.JCL:1, :24
    }

    // ------------------------------------------------------------------------------------------------------ helpers

    static List<String> normalized(List<String> lines) {
        return lines.stream().map(String::stripTrailing).filter(l -> !l.isEmpty()).toList();
    }

    /** The lines as fixed-length records of code page 037, blank-padded. */
    static byte[] records(List<String> lines, int length) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (String l : lines) {
            out.writeBytes(EBCDIC.encode(String.format("%-" + length + "s", l)));
        }
        return out.toByteArray();
    }

    /** The bytes of a file the server received in the folder, read from the container, not through FTP. */
    static byte[] received(String name) throws IOException {
        Path copy = Files.createTempFile(DATASETS, "received", ".bin");
        ftp.copyFileFromContainer(FOLDER + "/" + name, copy.toString());
        return Files.readAllBytes(copy);
    }

    static List<String> list(String folder) throws Exception {
        return exec("ls", "-A", folder).getStdout().lines().toList();
    }

    static ExecResult exec(String... command) throws Exception {
        ExecResult r;
        try {
            r = ftp.execInContainer(command);
        } catch (Exception e) {
            throw new IllegalStateException(String.join(" ", command) + ": " + e.getMessage() + "\n" + serverState(), e);
        }
        if (r.getExitCode() != 0) {
            throw new IllegalStateException(String.join(" ", command) + ": exit code " + r.getExitCode() + ", "
                    + r.getStderr() + "\n" + serverState());
        }
        return r;
    }

    /**
     * What Docker says of the FTP server's container (running or not, exit code, killed for memory, error) and its
     * output, so that a test failing because the server is gone says why (decision EER5).
     */
    static String serverState() {
        if (ftp == null || ftp.getContainerId() == null) {
            return "FTP server: no container";
        }
        StringBuilder s = new StringBuilder("FTP server container ").append(ftp.getContainerId()).append(": ");
        try {
            InspectContainerResponse.ContainerState state = DockerClientFactory.instance().client()
                    .inspectContainerCmd(ftp.getContainerId()).exec().getState();
            s.append("status=").append(state.getStatus()).append(" running=").append(state.getRunning())
                    .append(" exitCode=").append(state.getExitCodeLong()).append(" oomKilled=")
                    .append(state.getOOMKilled()).append(" error=").append(state.getError()).append(" startedAt=")
                    .append(state.getStartedAt()).append(" finishedAt=").append(state.getFinishedAt());
        } catch (RuntimeException e) {
            s.append("state not readable: ").append(e);
        }
        try {
            s.append("\n--- its output ---\n").append(ftp.getLogs()).append("--- end of its output ---");
        } catch (RuntimeException e) {
            s.append("\noutput not readable: ").append(e);
        }
        return s.toString();
    }

    /** At the end of a failed test, the state and output of the FTP server, whatever the failure. */
    @RegisterExtension
    static final TestWatcher SERVER_STATE_ON_FAILURE = new TestWatcher() {
        @Override
        public void testFailed(ExtensionContext context, Throwable cause) {
            System.out.println("ExternalEdgesIT: " + context.getDisplayName() + " failed; " + serverState());
        }
    };

    /**
     * Starts the FTP server on the network of the container this test runs in (the {@code test} service of
     * compose.yaml), and keeps its address there. The container's hostname is its id, as Docker sets it.
     */
    static synchronized void startFtpServer() {
        if (ftp != null) {
            return;
        }
        DockerClient docker = DockerClientFactory.instance().client();
        String self;
        try {
            self = java.net.InetAddress.getLocalHost().getHostName();
        } catch (IOException e) {
            throw new IllegalStateException("the hostname of the test container cannot be read", e);
        }
        Map<String, ContainerNetwork> networks = docker.inspectContainerCmd(self).exec().getNetworkSettings().getNetworks();
        if (networks.isEmpty()) {
            throw new IllegalStateException("the test container " + self + " is on no network");
        }
        String network = networks.keySet().iterator().next();
        ftp = new GenericContainer<>(ServiceImages.ftp())
                .withNetworkMode(network)
                // An init process as PID 1 (Docker's, as `docker run --init`), so that vsftpd is not PID 1: as PID 1
                // it inherits the orphaned processes of its sessions, and when it reaps one it did not fork it dies
                // of SIGSEGV (exit code 139), after a varying number of sessions, sometimes the first (EER6).
                .withCreateContainerCmdModifier(c -> {
                    c.withHostName(FTP_HOSTNAME);
                    c.getHostConfig().withInit(true);
                })
                .withEnv("FTP_USER", FTP_USER)
                .withEnv("FTP_PASS", FTP_PASSWORD)
                .withEnv("PUBLIC_IP", FTP_HOSTNAME)
                .waitingFor(Wait.forHealthcheck());
        ftp.start();
        ftpAddress = ftp.getContainerInfo().getNetworkSettings().getNetworks().get(network).getIpAddress();
    }
}
