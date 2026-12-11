-- The hierarchical (IMS) database DBPAUTP0 as segment tables (decision S2, unit loader-ims-database, decision I2):
-- one table per segment type of legacy/app/app-authorization-ims-db2-mq/ims/DBPAUTP0.dbd, each with its parent
-- key and its sequence field, and a typed column per field of the segment copybook (data/layouts.json; the map the
-- loader reads is src/main/resources/dbpautp0.json). Context authorizations, schema as in V3.
-- Decisions of this migration (destination/loader/IMS.md):
--   * The sequence fields are kept as their bytes (bytea): IMS orders a segment by the bytes of its sequence field,
--     and the sample holds a root whose key is six spaces (X'40'), which is not a number; it is unloaded last, after
--     X'00000000048C', as byte order puts it. PostgreSQL orders bytea as unsigned bytes too.
--   * A numeric field holds a value (typed column) only if the codec gives its bytes back unchanged; otherwise the
--     column is NULL and the bytes are kept in raw_numeric_bytes, the fields concatenated in offset order. This
--     carries the root above (six packed fields of spaces, two halfword counts of X'4040' = 16448, more than
--     PIC S9(4)) without repairing it; nothing in the sample is NULL otherwise.
--   * FILLER bytes are kept as in D16 (filler_bytes).
--   * unload_bytes: the bytes of the unload record of DFSURGU0 that are not the segment (35 after the record
--     descriptor word, 1 after the segment), kept so that the unloader gives the file back; NULL for a segment that
--     did not come from an unload file.

CREATE SCHEMA IF NOT EXISTS authorizations;

-- DBPAUTP0.dbd:28-32: root segment PAUTSUM0, 100 bytes, sequence field ACCNTID (START=1, BYTES=6, unique);
-- layout CIPAUSMY (legacy/app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy:19-31).
CREATE TABLE authorizations.pautsum0 (
    accntid                         bytea NOT NULL CHECK (octet_length(accntid) = 6),
    pa_acct_id                      numeric(11),
    pa_cust_id                      numeric(9),
    pa_auth_status                  char(1) COLLATE "C" NOT NULL,
    pa_account_status_1             char(2) COLLATE "C" NOT NULL,
    pa_account_status_2             char(2) COLLATE "C" NOT NULL,
    pa_account_status_3             char(2) COLLATE "C" NOT NULL,
    pa_account_status_4             char(2) COLLATE "C" NOT NULL,
    pa_account_status_5             char(2) COLLATE "C" NOT NULL,
    pa_credit_limit                 numeric(11,2),
    pa_cash_limit                   numeric(11,2),
    pa_credit_balance               numeric(11,2),
    pa_cash_balance                 numeric(11,2),
    pa_approved_auth_cnt            numeric(4),
    pa_declined_auth_cnt            numeric(4),
    pa_approved_auth_amt            numeric(11,2),
    pa_declined_auth_amt            numeric(11,2),
    filler_bytes                    bytea NOT NULL,
    raw_numeric_bytes               bytea NOT NULL,
    unload_bytes                    bytea,
    -- DBPAUTX0.dbd:27-31: the index database of this HIDAM database, one entry per root on ACCNTID (LCHILD
    -- POINTER=INDX, DBPAUTP0.dbd:31-32). In SQL it is the index of the primary key, named as the index segment.
    CONSTRAINT pautindx PRIMARY KEY (accntid)
);

-- DBPAUTP0.dbd:36-37: segment PAUTDTL1, child of PAUTSUM0, 200 bytes, sequence field PAUT9CTS (START=1, BYTES=8,
-- TYPE=C, unique under its parent); layout CIPAUDTY (cpy/CIPAUDTY.cpy:19-54). The parent key is the root's
-- ACCNTID: IMS keeps it in the concatenated key, not in the segment. Deleting a root deletes its children, as DL/I
-- DLET does; CBPAUP0C deletes a root whatever children remain (CBPAUP0C.cbl:156-157, :335).
CREATE TABLE authorizations.pautdtl1 (
    accntid                         bytea NOT NULL,
    paut9cts                        bytea NOT NULL CHECK (octet_length(paut9cts) = 8),
    pa_auth_date_9c                 numeric(5),
    pa_auth_time_9c                 numeric(9),
    pa_auth_orig_date               char(6) COLLATE "C" NOT NULL,
    pa_auth_orig_time               char(6) COLLATE "C" NOT NULL,
    pa_card_num                     char(16) COLLATE "C" NOT NULL,
    pa_auth_type                    char(4) COLLATE "C" NOT NULL,
    pa_card_expiry_date             char(4) COLLATE "C" NOT NULL,
    pa_message_type                 char(6) COLLATE "C" NOT NULL,
    pa_message_source               char(6) COLLATE "C" NOT NULL,
    pa_auth_id_code                 char(6) COLLATE "C" NOT NULL,
    pa_auth_resp_code               char(2) COLLATE "C" NOT NULL,
    pa_auth_resp_reason             char(4) COLLATE "C" NOT NULL,
    pa_processing_code              numeric(6),
    pa_transaction_amt              numeric(12,2),
    pa_approved_amt                 numeric(12,2),
    pa_merchant_catagory_code       char(4) COLLATE "C" NOT NULL,
    pa_acqr_country_code            char(3) COLLATE "C" NOT NULL,
    pa_pos_entry_mode               numeric(2),
    pa_merchant_id                  char(15) COLLATE "C" NOT NULL,
    pa_merchant_name                char(22) COLLATE "C" NOT NULL,
    pa_merchant_city                char(13) COLLATE "C" NOT NULL,
    pa_merchant_state               char(2) COLLATE "C" NOT NULL,
    pa_merchant_zip                 char(9) COLLATE "C" NOT NULL,
    pa_transaction_id               char(15) COLLATE "C" NOT NULL,
    pa_match_status                 char(1) COLLATE "C" NOT NULL,
    pa_auth_fraud                   char(1) COLLATE "C" NOT NULL,
    pa_fraud_rpt_date               char(8) COLLATE "C" NOT NULL,
    filler_bytes                    bytea NOT NULL,
    raw_numeric_bytes               bytea NOT NULL,
    unload_bytes                    bytea,
    PRIMARY KEY (accntid, paut9cts),
    FOREIGN KEY (accntid) REFERENCES authorizations.pautsum0 (accntid) ON DELETE CASCADE
);

-- The two records of the unload file that are not segments: the header (first) and the statistics trailer (last),
-- kept as they are (their fields are not all understood; the trailer's counts are not recomputed).
CREATE TABLE authorizations.dbpautp0_unload_control (
    record_kind                     varchar(7) COLLATE "C" NOT NULL CHECK (record_kind IN ('header', 'trailer')),
    record                          bytea NOT NULL,
    PRIMARY KEY (record_kind)
);
