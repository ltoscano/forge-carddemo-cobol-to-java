# Step 2: the question asked and the answer given

Copied by the session that wrote the document (not an independent record: the folder holds no transcript). The
question was asked once, through the session's question tool, with two options ("Proceed", "Change something").

Question, verbatim:

> Preselected destination stack for CardDemo, from the census:
> • Java side: Java 25 LTS + Spring Boot + Spring Batch + Maven (11 batch programs run by JCL, 25 CICS online programs)
> • Data: PostgreSQL for all stores: 31 INDEXED + 21 SEQUENTIAL file selects (VSAM KSDS with 3 AIX, plus ESDS/RRDS), DB2 tables (32 EXEC SQL, 6 DDL), IMS HIDAM DB (4 DBD, 35 DL/I calls) → relational model
> • Messaging: Artemis (22 MQ calls in 3 programs: COPAUA0C, CODATE01, COACCT01)
> • UI: Angular web front end faithful to the 21 BMS maps (same fields, order, lengths, function keys)
> • Runtime: Docker Compose
> • Scope: everything in the tree, the 3 optional modules (IMS-DB2-MQ, DB2, VSAM-MQ) included; IMS flagged highest risk
> • Exclusions: none beyond in-memory databases and floating point for amounts
> • Adversarial review: one round by Codex CLI 0.172 (installed), read-only
>
> Proceed with this preselection?

Answer, verbatim: `Proceed`.
