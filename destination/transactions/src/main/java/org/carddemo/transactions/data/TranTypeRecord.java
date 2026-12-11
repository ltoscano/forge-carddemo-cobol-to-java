package org.carddemo.transactions.data;

/**
 * TRAN-TYPE-RECORD, a record of the transaction type file TRANTYPE ({@code legacy/app/cpy/CVTRA03Y.cpy:4-7}, 60
 * bytes). The RECORD KEY is TRAN-TYPE ({@code legacy/app/cbl/CBTRN03C.cbl:42}).
 *
 * @param tranType     TRAN-TYPE X(02)
 * @param tranTypeDesc TRAN-TYPE-DESC X(50)
 * @param filler       FILLER X(08), its bytes as 8 cp037 characters
 */
public record TranTypeRecord(String tranType, String tranTypeDesc, String filler) {

    /** Characters of FILLER ({@code CVTRA03Y.cpy:7}). */
    public static final int FILLER_LENGTH = 8;
}
