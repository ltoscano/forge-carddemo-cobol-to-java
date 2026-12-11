package org.carddemo.accounts.data;

import java.math.BigDecimal;
import java.util.List;

/**
 * A record of the statement work file AWS.M2.CARDDEMO.TRXFL.VSAM.KSDS: {@code TRNX-RECORD} of
 * {@code legacy/app/cpy/COSTM01.CPY} (350 bytes; FILLER X(20) not carried), the layout of decision D4. It is a copy
 * of the transaction master keyed by card number then transaction id ({@code legacy/app/jcl/CREASTMT.JCL}, SORT
 * FIELDS=(263,16,CH,A,1,16,CH,A)), read in key order by CBSTM03B ({@code legacy/app/cbl/CBSTM03B.CBL:31-35, 141}).
 * Amounts have scale 2.
 */
public record TrnxRecord(
        /** TRNX-CARD-NUM X(16), first part of TRNX-KEY. */
        String cardNum,
        /** TRNX-ID X(16), second part of TRNX-KEY. */
        String id,
        /** TRNX-TYPE-CD X(02). */
        String typeCd,
        /** TRNX-CAT-CD 9(04). */
        int catCd,
        /** TRNX-SOURCE X(10). */
        String source,
        /** TRNX-DESC X(100). */
        String desc,
        /** TRNX-AMT S9(09)V99. */
        BigDecimal amt,
        /** TRNX-MERCHANT-ID 9(09). */
        long merchantId,
        /** TRNX-MERCHANT-NAME X(50). */
        String merchantName,
        /** TRNX-MERCHANT-CITY X(50). */
        String merchantCity,
        /** TRNX-MERCHANT-ZIP X(10). */
        String merchantZip,
        /** TRNX-ORIG-TS X(26). */
        String origTs,
        /** TRNX-PROC-TS X(26). */
        String procTs) {

    /** TRNX-KEY (FD-TRNXS-ID of CBSTM03B): card number, then transaction id, compared as 32 characters in EBCDIC. */
    public record Key(String cardNum, String id) {

        List<String> parts() {
            return List.of(cardNum, id);
        }
    }

    public Key key() {
        return new Key(cardNum, id);
    }
}
