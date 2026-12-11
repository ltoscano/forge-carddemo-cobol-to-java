package org.carddemo.authorizations.data;

import java.math.BigDecimal;

/**
 * The host variables of table CARDDEMO.AUTHFRDS, {@code DCLAUTHFRDS} of the DCLGEN
 * {@code legacy/app/app-authorization-ims-db2-mq/dcl/AUTHFRDS.dcl}, as COPAUS2C fills them before its INSERT
 * ({@code cbl/COPAUS2C.cbl:122-151}). Text is the field's value at its length (cp037 characters; LOW-VALUES as
 * {@code Text} of the shared core gives them); FRAUD-RPT-DATE is left out, because neither statement reads it (both set
 * FRAUD_RPT_DATE = CURRENT DATE).
 *
 * @param cardNum              CARD-NUM X(16)
 * @param authTs               AUTH-TS X(26), the text TIMESTAMP_FORMAT reads ({@link AuthFraudTable})
 * @param authType             AUTH-TYPE X(4)
 * @param cardExpiryDate       CARD-EXPIRY-DATE X(4)
 * @param messageType          MESSAGE-TYPE X(6)
 * @param messageSource        MESSAGE-SOURCE X(6)
 * @param authIdCode           AUTH-ID-CODE X(6)
 * @param authRespCode         AUTH-RESP-CODE X(2)
 * @param authRespReason       AUTH-RESP-REASON X(4)
 * @param processingCode       PROCESSING-CODE X(6)
 * @param transactionAmt       TRANSACTION-AMT S9(10)V9(2) COMP-3
 * @param approvedAmt          APPROVED-AMT S9(10)V9(2) COMP-3
 * @param merchantCatagoryCode MERCHANT-CATAGORY-CODE X(4)
 * @param acqrCountryCode      ACQR-COUNTRY-CODE X(3)
 * @param posEntryMode         POS-ENTRY-MODE S9(4) COMP
 * @param merchantId           MERCHANT-ID X(15)
 * @param merchantNameLen      MERCHANT-NAME-LEN S9(4) COMP, the length of the VARCHAR(22)
 * @param merchantNameText     MERCHANT-NAME-TEXT X(22)
 * @param merchantCity         MERCHANT-CITY X(13)
 * @param merchantState        MERCHANT-STATE X(2)
 * @param merchantZip          MERCHANT-ZIP X(9)
 * @param transactionId        TRANSACTION-ID X(15)
 * @param matchStatus          MATCH-STATUS X(1)
 * @param authFraud            AUTH-FRAUD X(1)
 * @param acctId               ACCT-ID S9(11)V COMP-3
 * @param custId               CUST-ID S9(9)V COMP-3
 */
public record DclAuthfrds(String cardNum, String authTs, String authType, String cardExpiryDate, String messageType,
        String messageSource, String authIdCode, String authRespCode, String authRespReason, String processingCode,
        BigDecimal transactionAmt, BigDecimal approvedAmt, String merchantCatagoryCode, String acqrCountryCode,
        int posEntryMode, String merchantId, int merchantNameLen, String merchantNameText, String merchantCity,
        String merchantState, String merchantZip, String transactionId, String matchStatus, String authFraud,
        BigDecimal acctId, BigDecimal custId) {

    public DclAuthfrds {
        text("CARD-NUM", cardNum, 16);
        text("AUTH-TS", authTs, 26);
        text("AUTH-TYPE", authType, 4);
        text("CARD-EXPIRY-DATE", cardExpiryDate, 4);
        text("MESSAGE-TYPE", messageType, 6);
        text("MESSAGE-SOURCE", messageSource, 6);
        text("AUTH-ID-CODE", authIdCode, 6);
        text("AUTH-RESP-CODE", authRespCode, 2);
        text("AUTH-RESP-REASON", authRespReason, 4);
        text("PROCESSING-CODE", processingCode, 6);
        decimal("TRANSACTION-AMT", transactionAmt, 10, 2);
        decimal("APPROVED-AMT", approvedAmt, 10, 2);
        text("MERCHANT-CATAGORY-CODE", merchantCatagoryCode, 4);
        text("ACQR-COUNTRY-CODE", acqrCountryCode, 3);
        if (posEntryMode < -9999 || posEntryMode > 9999) {
            throw new IllegalArgumentException("POS-ENTRY-MODE is S9(4), not " + posEntryMode);
        }
        text("MERCHANT-ID", merchantId, 15);
        if (merchantNameLen < 0 || merchantNameLen > 22) {
            throw new IllegalArgumentException("MERCHANT-NAME-LEN of a VARCHAR(22) is 0 to 22, not " + merchantNameLen);
        }
        text("MERCHANT-NAME-TEXT", merchantNameText, 22);
        text("MERCHANT-CITY", merchantCity, 13);
        text("MERCHANT-STATE", merchantState, 2);
        text("MERCHANT-ZIP", merchantZip, 9);
        text("TRANSACTION-ID", transactionId, 15);
        text("MATCH-STATUS", matchStatus, 1);
        text("AUTH-FRAUD", authFraud, 1);
        decimal("ACCT-ID", acctId, 11, 0);
        decimal("CUST-ID", custId, 9, 0);
    }

    /** MERCHANT_NAME as DB2 receives the VARCHAR host variable: the first MERCHANT-NAME-LEN characters of the text. */
    public String merchantName() {
        return merchantNameText.substring(0, merchantNameLen);
    }

    private static void text(String field, String value, int length) {
        if (value == null || value.length() != length) {
            throw new IllegalArgumentException(field + " is X(" + length + "): a value of " + length + " characters, not "
                    + (value == null ? "none" : "'" + value + "'"));
        }
    }

    /** A packed field: refused if it holds more digits than its picture, so that no column rounds it. */
    private static void decimal(String field, BigDecimal value, int integerDigits, int scale) {
        if (value == null || value.scale() > scale || value.precision() - value.scale() > integerDigits) {
            throw new IllegalArgumentException(field + " is S9(" + integerDigits + ")V9(" + scale + "), not " + value);
        }
    }
}
