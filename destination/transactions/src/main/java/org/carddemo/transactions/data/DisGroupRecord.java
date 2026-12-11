package org.carddemo.transactions.data;

import java.math.BigDecimal;

/**
 * DIS-GROUP-RECORD, a record of the disclosure group file DISCGRP ({@code legacy/app/cpy/CVTRA02Y.cpy:4-10}, 50
 * bytes).
 *
 * @param key        DIS-GROUP-KEY, the RECORD KEY ({@code legacy/app/cbl/CBACT04C.cbl:50}, 16 bytes)
 * @param disIntRate DIS-INT-RATE S9(04)V99, scale 2
 * @param filler     FILLER X(28), its bytes as 28 cp037 characters
 */
public record DisGroupRecord(Key key, BigDecimal disIntRate, String filler) {

    /** Characters of FILLER ({@code CVTRA02Y.cpy:10}). */
    public static final int FILLER_LENGTH = 28;

    /**
     * DIS-GROUP-KEY ({@code CVTRA02Y.cpy:5-8}).
     *
     * @param disAcctGroupId DIS-ACCT-GROUP-ID X(10)
     * @param disTranTypeCd  DIS-TRAN-TYPE-CD X(02)
     * @param disTranCatCd   DIS-TRAN-CAT-CD 9(04)
     */
    public record Key(String disAcctGroupId, String disTranTypeCd, int disTranCatCd) {
    }
}
