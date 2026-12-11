package org.carddemo.sharedcore.batch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.carddemo.sharedcore.codec.CodePage;
import org.carddemo.sharedcore.program.Dataset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * The FILE STATUS of each statement on a sequential file, on a temporary directory. Expected values: the statuses
 * the programs test, line cited; the others as the reference runtime answered them (probe
 * {@code src/test/resources/batch/file-status-probe/output.txt}, line quoted). The format of a variable-length file
 * is decision P5 (RDW: length plus 4, big-endian, then two zero bytes).
 */
class SequentialFileTest {

    @TempDir
    Path dir;
    TestSteps steps;

    @BeforeEach
    void setUp() {
        steps = new TestSteps().dataset(Dataset.file("PSFILE", dir.resolve("ps"))).dataset(Dataset.file("VBFILE", dir.resolve("vb")));
    }

    private static byte[] ebcdic(String s) {
        return CodePage.CP037.encode(s);
    }

    /**
     * "PS OPEN INPUT MISSING 35", "PS OPEN OUTPUT 00", "PS WRITE 00", "PS OPEN EXTEND 00", "PS READ 1 00 AAAA111111",
     * "PS READ 2 00 BBBB222222", "PS READ 3 10" (CBTRN02C.cbl:347-351 tests 00 and 10), "PS READ AFTER END 46".
     */
    @Test
    void write_extend_then_read_to_the_end() throws IOException {
        SequentialFile f = SequentialFile.fixed(steps.step(), "PSFILE", 10);

        assertThat(f.open(OpenMode.INPUT)).isEqualTo("35");
        assertThat(f.open(OpenMode.EXTEND)).isEqualTo("35");
        assertThat(f.open(OpenMode.OUTPUT)).isEqualTo("00");
        assertThat(f.write(ebcdic("AAAA111111"))).isEqualTo("00");
        assertThat(Files.readAllBytes(dir.resolve("ps"))).isEqualTo(ebcdic("AAAA111111"));   // on the file before CLOSE
        assertThat(f.close()).isEqualTo("00");
        assertThat(f.open(OpenMode.EXTEND)).isEqualTo("00");
        assertThat(f.write(ebcdic("BBBB222222"))).isEqualTo("00");
        assertThat(f.close()).isEqualTo("00");

        assertThat(f.open(OpenMode.INPUT)).isEqualTo("00");
        assertThat(f.read()).isEqualTo("00");
        assertThat(f.recordRead()).hasValueSatisfying(r -> assertThat(r).isEqualTo(ebcdic("AAAA111111")));
        assertThat(f.read()).isEqualTo("00");
        assertThat(f.recordRead()).hasValueSatisfying(r -> assertThat(r).isEqualTo(ebcdic("BBBB222222")));
        assertThat(f.read()).isEqualTo("10");
        assertThat(f.recordRead()).isEmpty();
        assertThat(f.read()).isEqualTo("46");
        assertThat(f.close()).isEqualTo("00");
        assertThat(steps.announced).contains("OPEN PSFILE", "WRITE PSFILE", "READ PSFILE", "CLOSE PSFILE");
    }

    /** "PS READ NOT OPEN 47", "PS CLOSE NOT OPEN 42", "PS WRITE NOT OPEN 48", "PS OPEN WHEN OPEN 41", "PS READ WHEN OUTPUT 47", "PS WRITE WHEN INPUT 48". */
    @Test
    void statements_the_open_mode_does_not_allow() {
        SequentialFile f = SequentialFile.fixed(steps.step(), "PSFILE", 10);

        assertThat(f.read()).isEqualTo("47");
        assertThat(f.close()).isEqualTo("42");
        assertThat(f.write(ebcdic("AAAA111111"))).isEqualTo("48");
        assertThat(f.open(OpenMode.OUTPUT)).isEqualTo("00");
        assertThat(f.open(OpenMode.OUTPUT)).isEqualTo("41");
        assertThat(f.read()).isEqualTo("47");
        f.close();
        f.open(OpenMode.INPUT);
        assertThat(f.write(ebcdic("AAAA111111"))).isEqualTo("48");
    }

    /** OPEN OUTPUT of a file that has records empties it. */
    @Test
    void output_empties_the_file() throws IOException {
        Files.write(dir.resolve("ps"), ebcdic("OLDOLDOLD1"));
        SequentialFile f = SequentialFile.fixed(steps.step(), "PSFILE", 10);

        f.open(OpenMode.OUTPUT);
        f.close();

        assertThat(Files.size(dir.resolve("ps"))).isZero();
    }

    /** P5: each record after its RDW; CBACT01C.cbl:80-85 declares VBRC-FILE of 10 to 80 bytes; a record outside them is 44, not written. */
    @Test
    void variable_length_records_carry_their_rdw() throws IOException {
        SequentialFile f = SequentialFile.variable(steps.step(), "VBFILE", 10, 80);
        f.open(OpenMode.OUTPUT);

        assertThat(f.write(ebcdic("123456789012"))).isEqualTo("00");
        assertThat(f.write(ebcdic("123456789"))).isEqualTo("44");
        assertThat(f.write(ebcdic("x".repeat(81)))).isEqualTo("44");
        f.close();

        byte[] file = Files.readAllBytes(dir.resolve("vb"));
        assertThat(file).hasSize(16);
        assertThat(new byte[] {file[0], file[1], file[2], file[3]}).isEqualTo(new byte[] {0, 16, 0, 0});
        f.open(OpenMode.INPUT);
        assertThat(f.read()).isEqualTo("00");
        assertThat(f.recordRead()).hasValueSatisfying(r -> assertThat(r).isEqualTo(ebcdic("123456789012")));
        assertThat(f.read()).isEqualTo("10");
    }

    /** A fixed record of the wrong length is a defect of the translation, not a status. A file cut inside a record is a data error. */
    @Test
    void wrong_lengths_are_refused() throws IOException {
        SequentialFile f = SequentialFile.fixed(steps.step(), "PSFILE", 10);
        f.open(OpenMode.OUTPUT);
        assertThatThrownBy(() -> f.write(ebcdic("SHORT"))).isInstanceOf(IllegalArgumentException.class);
        f.close();
        Files.write(dir.resolve("ps"), ebcdic("AAAA111111BBBB"));
        f.open(OpenMode.INPUT);
        f.read();
        assertThatThrownBy(f::read).isInstanceOf(IllegalStateException.class).hasMessageContaining("ends inside a record");
    }

    /** Decision PC1: OPEN forced 00 on a dataset that is not there is performed (an empty file); WRITE forced 34 is not performed. */
    @Test
    void forced_answers() throws IOException {
        steps.force("OPEN", "PSFILE", "00");
        SequentialFile f = SequentialFile.fixed(steps.step(), "PSFILE", 10);

        assertThat(f.open(OpenMode.INPUT)).isEqualTo("00");
        assertThat(f.read()).isEqualTo("10");
        f.close();
        assertThat(dir.resolve("ps")).doesNotExist();
        f.open(OpenMode.OUTPUT);
        steps.force("WRITE", "PSFILE", "34");
        assertThat(f.write(ebcdic("AAAA111111"))).isEqualTo("34");
        assertThat(f.status()).isEqualTo("34");
        assertThat(Files.size(dir.resolve("ps"))).isZero();
    }
}
