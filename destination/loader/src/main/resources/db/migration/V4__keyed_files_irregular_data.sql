-- What the generated tables (V2, schema.py) cannot express, each with its decision in decision-log.md.

-- D16. The bytes of a record that have no column (FILLER) are kept as they are, so that the unloader gives
-- the record back: in the samples they hold spaces in five files, character zeros in four, and low values
-- followed by "00000100" in the one record of the transaction master (data/REPORT.md, section 3).
-- One column per table that has such bytes (tables.json, "no_column"), the ranges concatenated in offset order.
ALTER TABLE accounts.acctdata          ADD COLUMN filler_bytes bytea NOT NULL;
ALTER TABLE accounts.custdata          ADD COLUMN filler_bytes bytea NOT NULL;
ALTER TABLE accounts.trxfl             ADD COLUMN filler_bytes bytea NOT NULL;
ALTER TABLE cards.carddata             ADD COLUMN filler_bytes bytea NOT NULL;
ALTER TABLE cards.cardxref             ADD COLUMN filler_bytes bytea NOT NULL;
ALTER TABLE transactions.discgrp       ADD COLUMN filler_bytes bytea NOT NULL;
ALTER TABLE transactions.tcatbalf      ADD COLUMN filler_bytes bytea NOT NULL;
ALTER TABLE transactions.trancatg      ADD COLUMN filler_bytes bytea NOT NULL;
ALTER TABLE transactions.transact      ADD COLUMN filler_bytes bytea NOT NULL;
ALTER TABLE transactions.trantype      ADD COLUMN filler_bytes bytea NOT NULL;

-- D15. The record the load job puts in the transaction master (legacy/app/jcl/TRANFILE.jcl:70-74, file
-- AWS.M2.CARDDEMO.DALYTRAN.PS.INIT) holds low values in its numeric fields. A numeric column holds NULL
-- for a field that is low values and nothing else; any other bytes that are not a number fail the load.
ALTER TABLE transactions.transact ALTER COLUMN tran_cat_cd      DROP NOT NULL;
ALTER TABLE transactions.transact ALTER COLUMN tran_amt         DROP NOT NULL;
ALTER TABLE transactions.transact ALTER COLUMN tran_merchant_id DROP NOT NULL;
