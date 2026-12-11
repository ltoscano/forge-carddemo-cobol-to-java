package org.carddemo.sharedcore.codec;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.HexFormat;
import org.carddemo.sharedcore.profile.CompilerProfile;
import org.junit.jupiter.api.Test;

/**
 * Rules of the codec that the vectors cannot show. Each test says where its expectation comes from.
 */
class CodecRulesTest {

    static final CodePage CP037 = CodePage.CP037;
    static final FieldCodec CODEC = new FieldCodec(CP037, CompilerProfile.PROVISIONAL);
    static final HexFormat HEX = HexFormat.of();

    /**
     * Every byte of cp037 maps to one character and back: a record decoded and encoded again is byte-identical. This
     * test found that the JDK charset IBM037 alone is not bijective (X'25'); see CodePage.
     */
    @Test
    void text_round_trip_of_every_byte_is_identical() {
        byte[] all = new byte[256];
        for (int i = 0; i < 256; i++) {
            all[i] = (byte) i;
        }
        assertThat(Text.encode(Text.decode(all, CP037), FieldType.alphanumeric(256, false), CP037)).isEqualTo(all);
    }

    /**
     * Invalid data is reported, not repaired. Expected: IBM documentation of zoned and packed formats (digits 0-9,
     * sign half-byte A-F); not verified by execution.
     */
    @Test
    void invalid_numeric_data_is_reported_not_verified_by_execution() {
        FieldType zoned = FieldType.of("S9(4)", Usage.DISPLAY);
        FieldType packed = FieldType.of("S9(4)", Usage.COMP_3);
        assertThat(CODEC.decode(zoned, CP037.encode("12 4"))).isInstanceOf(Decoded.Invalid.class);
        assertThat(CODEC.decode(zoned, HEX.parseHex("F1F2F3"))).isInstanceOf(Decoded.Invalid.class);
        assertThat(CODEC.decode(packed, HEX.parseHex("01234A"))).isEqualTo(new Decoded.Valid(new BigDecimal("1234")));
        assertThat(CODEC.decode(packed, HEX.parseHex("0A234C"))).isInstanceOf(Decoded.Invalid.class);
        assertThat(CODEC.decode(packed, HEX.parseHex("012345"))).isInstanceOf(Decoded.Invalid.class);
        assertThatThrownBy(() -> CODEC.decode(zoned, CP037.encode("12 4")).orThrow()).isInstanceOf(IllegalStateException.class);
    }

    /** NUMPROC(NOPFD) accepts the non-preferred signs: B and D negative, A, C, E, F positive (IBM documentation; not verified by execution). */
    @Test
    void non_preferred_signs_are_accepted_numproc_nopfd_not_verified_by_execution() {
        FieldType packed = FieldType.of("S9(3)", Usage.COMP_3);
        assertThat(CODEC.decode(packed, HEX.parseHex("123B")).orThrow()).isEqualByComparingTo("-123");
        assertThat(CODEC.decode(packed, HEX.parseHex("123E")).orThrow()).isEqualByComparingTo("123");
        assertThat(CODEC.decode(FieldType.of("S9(3)", Usage.DISPLAY), HEX.parseHex("F1F2B3")).orThrow()).isEqualByComparingTo("-123");
    }

    /** encode refuses what the field cannot hold: truncation is a Store operation, never an accident. */
    @Test
    void encode_refuses_a_value_that_does_not_fit() {
        FieldType t = FieldType.of("S9(4)V99", Usage.DISPLAY);
        assertThatThrownBy(() -> CODEC.encode(t, new BigDecimal("12345.00"))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> CODEC.encode(t, new BigDecimal("1.234"))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> CODEC.encode(FieldType.of("9(4)", Usage.COMP), new BigDecimal("-1"))).isInstanceOf(IllegalArgumentException.class);
    }

    /** TRUNC(BIN) keeps the binary capacity (IBM documentation; GnuCOBOL without -fbinary-truncate; not verified by execution here). */
    @Test
    void binary_truncation_depends_on_the_profile_trunc_bin_not_verified_by_execution() {
        CompilerProfile bin = new CompilerProfile(CompilerProfile.Trunc.BIN, CompilerProfile.Arith.COMPAT, CompilerProfile.NumProc.NOPFD);
        FieldType t = FieldType.of("S9(4)", Usage.COMP);
        assertThat(Store.move(new BigDecimal("12345"), t, CompilerProfile.PROVISIONAL)).isEqualByComparingTo("2345");
        assertThat(Store.move(new BigDecimal("12345"), t, bin)).isEqualByComparingTo("12345");
        assertThat(Store.move(new BigDecimal("40000"), t, bin)).isEqualByComparingTo("-25536");
        assertThatThrownBy(() -> new CompilerProfile(CompilerProfile.Trunc.OPT, CompilerProfile.Arith.COMPAT, CompilerProfile.NumProc.NOPFD))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void sizes_of_fields() {
        assertThat(FieldType.of("S9(4)", Usage.COMP).byteLength()).isEqualTo(2);
        assertThat(FieldType.of("S9(5)", Usage.COMP).byteLength()).isEqualTo(4);
        assertThat(FieldType.of("S9(10)V99", Usage.COMP).byteLength()).isEqualTo(8);
        assertThat(FieldType.of("S9(10)V99", Usage.COMP_3).byteLength()).isEqualTo(7);
        assertThat(FieldType.of("9(3)", Usage.COMP_3).byteLength()).isEqualTo(2);
        assertThat(FieldType.of("X(50)", Usage.DISPLAY).byteLength()).isEqualTo(50);
    }

    @Test
    void edit_symbols_not_used_by_the_legacy_are_refused() {
        assertThatThrownBy(() -> NumericEdit.format(BigDecimal.ONE, "$$$9.99CR")).isInstanceOf(IllegalArgumentException.class);
    }
}
