package org.carddemo.transactions.data;

import java.math.BigDecimal;

/**
 * TRAN-CAT-BAL-RECORD, a record of the transaction category balance file TCATBALF
 * ({@code legacy/app/cpy/CVTRA01Y.cpy:4-10}, 50 bytes).
 *
 * @param key    TRAN-CAT-KEY, the RECORD KEY ({@code legacy/app/cbl/CBTRN02C.cbl:60}, 17 bytes)
 * @param tranCatBal TRAN-CAT-BAL S9(09)V99, scale 2
 * @param filler FILLER X(22), its bytes as 22 cp037 characters: the program writes and rewrites the whole record it
 *               holds ({@code CBTRN02C.cbl:510}, {@code :528})
 */
public record TranCatBalRecord(Key key, BigDecimal tranCatBal, String filler) {

    /** Characters of FILLER ({@code CVTRA01Y.cpy:10}). */
    public static final int FILLER_LENGTH = 22;

    /**
     * TRAN-CAT-KEY ({@code CVTRA01Y.cpy:5-8}).
     *
     * @param trancatAcctId TRANCAT-ACCT-ID 9(11)
     * @param trancatTypeCd TRANCAT-TYPE-CD X(02)
     * @param trancatCd     TRANCAT-CD 9(04)
     */
    public record Key(long trancatAcctId, String trancatTypeCd, int trancatCd) {
    }
}
