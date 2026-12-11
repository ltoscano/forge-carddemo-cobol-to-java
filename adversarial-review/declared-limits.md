# Differences found by the adversarial review that are declared, not corrected

What step 9 found and the migration keeps as a known difference from the legacy, each with the decision that says
why. The paper states them among the limits. Everything else step 9 found is an open or closed issue labelled
`finding`.

## A record with non-numeric bytes in a numeric field cannot be loaded (issue #206, decision M99)

A keyed file of the legacy holds any bytes: a program that never tests a numeric field reads and shows a record
whose field holds spaces (`CBACT03C.cbl:78,96` with `XREF-CUST-ID 9(09)`; `CBCUS01C.cbl:78,96` with
`CUST-FICO-CREDIT-SCORE 9(03)`; exit 0, recorded in `adversarial-review/CBACT03C/cases/cust-id-not-numeric` and
`adversarial-review/CBCUS01C/cases/fico-not-numeric`). The destination stores those fields in numeric columns and
its loader refuses the record (`... not a number`), so the data never arrive. Only low values pass, as NULL
(decision D15).

Kept, because: no record of the legacy data has such a field (the loader loads every shipped file and gives it back
byte for byte, `data/REPORT.md`); the loader does not lose the record in silence, it stops and names record and
field; carrying raw bytes for every numeric field would give up the typed tables for all 44 programs to keep a
behaviour the legacy shows only on data it does not have. On a system whose files do hold such records the loader
reports each of them at the first load: that is where the decision is to be taken again.

## The reference by execution cannot judge the key order of keys that mix letters and digits (issue #211)

The runtime that executes the legacy here (GnuCOBOL) orders the keys of an indexed file by ASCII bytes, although
the programs are compiled with the EBCDIC collating sequence; a KSDS on z/OS orders them by EBCDIC bytes (lower
case, then upper case, then digits), which is the order the translation implements (decision S3). For keys of
digits only, as all the shipped ones are, the two orders are equal. For keys that mix letters and digits no
recording can say which side is right, and a file in EBCDIC key order cannot even be loaded by the runner
(`adversarial-review/CBACT03C/cases/card-num-collation`, recorded as not comparable). The translation follows
z/OS; this is not verified by execution.
