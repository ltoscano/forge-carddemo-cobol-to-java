package org.carddemo.exportimport.data;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import org.carddemo.sharedcore.batch.RecordLayout;

/**
 * One record of AWS.M2.CARDDEMO.EXPORT.DATA, {@code EXPORT-RECORD} of {@code legacy/app/cpy/CVEXPORT.cpy:9-18}, 500
 * bytes, as the table {@code export_import.export} holds it (migration V2, {@code data/tables.json}): the five fields
 * of the header, and EXPORT-RECORD-DATA as its 460 bytes (decision D7). EXPORT-RECORD-DATA is read five ways
 * (EXPORT-CUSTOMER-DATA, -ACCOUNT-, -TRANSACTION-, -CARD-XREF-, -CARD-DATA, {@code CVEXPORT.cpy:23-104}) and four of
 * them hold binary and packed fields, so the bytes are kept and the programs read them with the reading
 * EXPORT-REC-TYPE names ({@code legacy/app/cbl/CBIMPORT.cbl:272-285}).
 *
 * <p>The two programs move the record as a whole: CBEXPORT writes {@code EXPORT-OUTPUT-RECORD FROM EXPORT-RECORD}
 * ({@code CBEXPORT.cbl:301}), CBIMPORT reads {@code EXPORT-INPUT INTO EXPORT-RECORD} ({@code CBIMPORT.cbl:261}). The
 * 500 bytes of the record are {@link #image()}, and {@link #of(byte[])} gives the record of 500 bytes.
 *
 * @param recType     EXPORT-REC-TYPE X(1): C, A, X, T or D
 * @param timestamp   EXPORT-TIMESTAMP X(26)
 * @param sequenceNum EXPORT-SEQUENCE-NUM 9(9) COMP, the RECORD KEY of the file ({@code CBIMPORT.cbl:40})
 * @param branchId    EXPORT-BRANCH-ID X(4)
 * @param regionCode  EXPORT-REGION-CODE X(5)
 * @param recordData  EXPORT-RECORD-DATA X(460), its bytes in cp037
 */
public record ExportRecord(String recType, String timestamp, long sequenceNum, String branchId, String regionCode,
        byte[] recordData) {

    /** EXPORT-RECORD of CVEXPORT, laid out by its first reading (EXPORT-RECORD-DATA as X(460)). */
    private static final RecordLayout EXPORT_RECORD = RecordLayout.of("CVEXPORT:EXPORT-RECORD");

    /** The offset and length of EXPORT-RECORD-DATA ({@code data/tables.json}, column export_record_data). */
    static final int DATA_OFFSET = 40;
    static final int DATA_LENGTH = 460;

    public ExportRecord {
        if (recordData == null || recordData.length != DATA_LENGTH) {
            throw new IllegalArgumentException("EXPORT-RECORD-DATA has " + DATA_LENGTH + " bytes, not "
                    + (recordData == null ? "none" : recordData.length));
        }
        recordData = recordData.clone();
    }

    /** The record whose 500 bytes are {@code image} ({@code READ EXPORT-INPUT INTO EXPORT-RECORD}). */
    public static ExportRecord of(byte[] image) {
        Map<String, Object> v = EXPORT_RECORD.values(image);
        return new ExportRecord((String) v.get("EXPORT-REC-TYPE"), (String) v.get("EXPORT-TIMESTAMP"),
                ((BigDecimal) v.get("EXPORT-SEQUENCE-NUM")).longValueExact(), (String) v.get("EXPORT-BRANCH-ID"),
                (String) v.get("EXPORT-REGION-CODE"), Arrays.copyOfRange(image, DATA_OFFSET, DATA_OFFSET + DATA_LENGTH));
    }

    /** The 500 bytes of the record ({@code WRITE EXPORT-OUTPUT-RECORD FROM EXPORT-RECORD}). */
    public byte[] image() {
        byte[] base = new byte[EXPORT_RECORD.length()];
        System.arraycopy(recordData, 0, base, DATA_OFFSET, DATA_LENGTH);
        Map<String, Object> header = new LinkedHashMap<>();
        header.put("EXPORT-REC-TYPE", recType);
        header.put("EXPORT-TIMESTAMP", timestamp);
        header.put("EXPORT-SEQUENCE-NUM", sequenceNum);
        header.put("EXPORT-BRANCH-ID", branchId);
        header.put("EXPORT-REGION-CODE", regionCode);
        return EXPORT_RECORD.bytes(base, header);
    }

    @Override
    public byte[] recordData() {
        return recordData.clone();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof ExportRecord r && sequenceNum == r.sequenceNum && recType.equals(r.recType)
                && timestamp.equals(r.timestamp) && branchId.equals(r.branchId) && regionCode.equals(r.regionCode)
                && Arrays.equals(recordData, r.recordData);
    }

    @Override
    public int hashCode() {
        return Long.hashCode(sequenceNum) * 31 + Arrays.hashCode(recordData);
    }

    @Override
    public String toString() {
        return "ExportRecord[" + recType + "|" + timestamp + "|" + sequenceNum + "|" + branchId + "|" + regionCode + "|"
                + HexFormat.of().formatHex(recordData) + "]";
    }
}
