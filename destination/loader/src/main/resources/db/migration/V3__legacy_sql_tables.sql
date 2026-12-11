-- Tables the legacy already defines in SQL (DB2), copied from its DDL column by column (decision D14 of
-- decision-log.md). One schema per bounded context, as for the keyed files (M20). Types:
--   CHAR(n) -> char(n) COLLATE "C"     VARCHAR(n) -> varchar(n) COLLATE "C"     DECIMAL(p,s) -> numeric(p,s)
--   SMALLINT -> smallint                TIMESTAMP -> timestamp(6) (DB2 default precision)   DATE -> date
-- NOT NULL, primary keys, the foreign key and the indexes are as in the DDL. A DB2 unique index that only
-- enforces the primary key (same columns, same order) is not repeated: the primary key creates it.

CREATE SCHEMA IF NOT EXISTS authorizations;

-- legacy/app/app-authorization-ims-db2-mq/ddl/AUTHFRDS.ddl
CREATE TABLE authorizations.authfrds (
    card_num                        char(16) COLLATE "C" NOT NULL,
    auth_ts                         timestamp(6) NOT NULL,
    auth_type                       char(4) COLLATE "C",
    card_expiry_date                char(4) COLLATE "C",
    message_type                    char(6) COLLATE "C",
    message_source                  char(6) COLLATE "C",
    auth_id_code                    char(6) COLLATE "C",
    auth_resp_code                  char(2) COLLATE "C",
    auth_resp_reason                char(4) COLLATE "C",
    processing_code                 char(6) COLLATE "C",
    transaction_amt                 numeric(12,2),
    approved_amt                    numeric(12,2),
    merchant_catagory_code          char(4) COLLATE "C",
    acqr_country_code               char(3) COLLATE "C",
    pos_entry_mode                  smallint,
    merchant_id                     char(15) COLLATE "C",
    merchant_name                   varchar(22) COLLATE "C",
    merchant_city                   char(13) COLLATE "C",
    merchant_state                  char(2) COLLATE "C",
    merchant_zip                    char(9) COLLATE "C",
    transaction_id                  char(15) COLLATE "C",
    match_status                    char(1) COLLATE "C",
    auth_fraud                      char(1) COLLATE "C",
    fraud_rpt_date                  date,
    acct_id                         numeric(11),
    cust_id                         numeric(9),
    PRIMARY KEY (card_num, auth_ts)
);
-- legacy/app/app-authorization-ims-db2-mq/ddl/XAUTHFRD.ddl: a different order from the primary key (AUTH_TS DESC)
CREATE UNIQUE INDEX xauthfrd ON authorizations.authfrds (card_num ASC, auth_ts DESC);

CREATE SCHEMA IF NOT EXISTS transaction_types;

-- legacy/app/app-transaction-type-db2/ddl/TRNTYPE.ddl (XTRNTYPE.ddl: same columns as the primary key)
CREATE TABLE transaction_types.transaction_type (
    tr_type                         char(2) COLLATE "C" NOT NULL,
    tr_description                  varchar(50) COLLATE "C" NOT NULL,
    PRIMARY KEY (tr_type)
);

-- legacy/app/app-transaction-type-db2/ddl/TRNTYCAT.ddl (XTRNTYCAT.ddl: same columns as the primary key).
-- No program reads this table, but its foreign key decides whether COTRTUPC can delete a transaction type:
-- the program tests SQLCODE -532 and asks to delete the child rows first
-- (legacy/app/app-transaction-type-db2/cbl/COTRTUPC.cbl:1637-1640).
CREATE TABLE transaction_types.transaction_type_category (
    trc_type_code                   char(2) COLLATE "C" NOT NULL,
    trc_type_category               char(4) COLLATE "C" NOT NULL,
    trc_cat_data                    varchar(50) COLLATE "C" NOT NULL,
    PRIMARY KEY (trc_type_code, trc_type_category),
    FOREIGN KEY (trc_type_code) REFERENCES transaction_types.transaction_type (tr_type) ON DELETE RESTRICT
);
