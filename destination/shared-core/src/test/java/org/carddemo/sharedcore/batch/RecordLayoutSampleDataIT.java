package org.carddemo.sharedcore.batch;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * A record of the sample data of the legacy ({@code LEGACY_DIR}, mounted in the test container), read and written
 * back with its layout. An integration test because it reads outside {@code destination/}, as the round trip of the
 * loader does. Expected values from the ASCII copy of the same file ({@code legacy/app/data/ASCII/acctdata.txt:1}).
 */
class RecordLayoutSampleDataIT {

    private static final RecordLayout ACCOUNT = RecordLayout.of("CVACT01Y:ACCOUNT-RECORD");

    /**
     * The first account of the sample data, read with the layout of CVACT01Y.cpy:4-17: the ASCII copy of the record
     * ({@code acctdata.txt:1}) reads 00000000001, Y, 00000001940{ (+194.00, the sign in the last byte), 00000020200{,
     * 00000010200{, 2014-11-20, 2025-05-20, 2025-05-20, 00000000000{, 00000000000{, A000000000. Written back, with
     * its FILLER kept, it is the same 300 bytes.
     */
    @Test
    void account_record_of_the_sample_data_reads_and_writes_back() throws IOException {
        byte[] file = Files.readAllBytes(Path.of(System.getenv().getOrDefault("LEGACY_DIR", "../../legacy"), "app/data/EBCDIC/AWS.M2.CARDDEMO.ACCTDATA.PS"));
        byte[] first = Arrays.copyOf(file, 300);

        Map<String, Object> v = ACCOUNT.values(first);

        assertThat(v.get("ACCT-ID")).isEqualTo(new BigDecimal("1"));
        assertThat(v.get("ACCT-ACTIVE-STATUS")).isEqualTo("Y");
        assertThat(v.get("ACCT-CURR-BAL")).isEqualTo(new BigDecimal("194.00"));
        assertThat(v.get("ACCT-CREDIT-LIMIT")).isEqualTo(new BigDecimal("2020.00"));
        assertThat(v.get("ACCT-CASH-CREDIT-LIMIT")).isEqualTo(new BigDecimal("1020.00"));
        assertThat(v.get("ACCT-OPEN-DATE")).isEqualTo("2014-11-20");
        assertThat(v.get("ACCT-REISSUE-DATE")).isEqualTo("2025-05-20");
        assertThat(v.get("ACCT-CURR-CYC-DEBIT")).isEqualTo(new BigDecimal("0.00"));
        assertThat(v.get("ACCT-ADDR-ZIP")).isEqualTo("A000000000");
        assertThat(ACCOUNT.bytes(first, v)).isEqualTo(first);
        assertThat(ACCOUNT.bytes(v)).isEqualTo(first);       // its FILLER X(178) is spaces
    }
}
