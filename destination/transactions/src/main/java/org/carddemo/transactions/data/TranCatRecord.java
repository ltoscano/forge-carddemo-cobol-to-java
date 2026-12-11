package org.carddemo.transactions.data;

/**
 * TRAN-CAT-RECORD, a record of the transaction category file TRANCATG ({@code legacy/app/cpy/CVTRA04Y.cpy:4-9}, 60
 * bytes).
 *
 * @param key             TRAN-CAT-KEY, the RECORD KEY ({@code legacy/app/cbl/CBTRN03C.cbl:48}, 6 bytes)
 * @param tranCatTypeDesc TRAN-CAT-TYPE-DESC X(50)
 * @param filler          FILLER X(04), its bytes as 4 cp037 characters
 */
public record TranCatRecord(Key key, String tranCatTypeDesc, String filler) {

    /** Characters of FILLER ({@code CVTRA04Y.cpy:9}). */
    public static final int FILLER_LENGTH = 4;

    /**
     * TRAN-CAT-KEY of CVTRA04Y ({@code CVTRA04Y.cpy:5-7}).
     *
     * @param tranTypeCd TRAN-TYPE-CD X(02)
     * @param tranCatCd  TRAN-CAT-CD 9(04)
     */
    public record Key(String tranTypeCd, int tranCatCd) {
    }
}
