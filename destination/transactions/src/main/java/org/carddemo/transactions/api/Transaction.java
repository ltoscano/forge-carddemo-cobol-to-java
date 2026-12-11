package org.carddemo.transactions.api;

import java.math.BigDecimal;

/**
 * A record of the transaction master, TRAN-RECORD ({@code legacy/app/cpy/CVTRA05Y.cpy:4-19}, 350 bytes), every field
 * as the file holds it.
 *
 * <p>The three numeric fields are null when their bytes are LOW-VALUES: the record of the sample of the master
 * ({@code legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.DALYTRAN.PS.INIT}) has X'00' there, and the table keeps them as NULL
 * (decision D15). A character field that holds X'00' holds U+0000 here (the cp037 character of that byte;
 * {@link org.carddemo.sharedcore.codec.ColumnText} writes it to the column).
 *
 * <p>FILLER X(20) is carried, as the 20 cp037 characters of its bytes, because a program writes the whole record it
 * holds: COBIL00C and COTRN02C INITIALIZE TRAN-RECORD, which leaves FILLER as the last READPREV left it, and WRITE it
 * ({@code legacy/app/cbl/COBIL00C.cbl:218}, {@code COTRN02C.cbl:450}).
 */
public record Transaction(
        /** TRAN-ID X(16). */
        String transactionId,
        /** TRAN-TYPE-CD X(02). */
        String typeCode,
        /** TRAN-CAT-CD 9(04); null when LOW-VALUES. */
        Integer categoryCode,
        /** TRAN-SOURCE X(10). */
        String source,
        /** TRAN-DESC X(100). */
        String description,
        /** TRAN-AMT S9(09)V99, scale 2; null when LOW-VALUES. */
        BigDecimal amount,
        /** TRAN-MERCHANT-ID 9(09); null when LOW-VALUES. */
        Long merchantId,
        /** TRAN-MERCHANT-NAME X(50). */
        String merchantName,
        /** TRAN-MERCHANT-CITY X(50). */
        String merchantCity,
        /** TRAN-MERCHANT-ZIP X(10). */
        String merchantZip,
        /** TRAN-CARD-NUM X(16). */
        String cardNumber,
        /** TRAN-ORIG-TS X(26), as stored. */
        String originTimestamp,
        /** TRAN-PROC-TS X(26), as stored; the key of the alternate index AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX. */
        String processingTimestamp,
        /** FILLER X(20), its bytes as 20 cp037 characters. */
        String filler) {

    /** Characters of FILLER ({@code CVTRA05Y.cpy:19}). */
    public static final int FILLER_LENGTH = 20;
}
