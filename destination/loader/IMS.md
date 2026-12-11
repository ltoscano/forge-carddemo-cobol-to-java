# The IMS database DBPAUTP0 in the destination

Written by unit `loader-ims-database` (decision I2). It records what the loader builds and what it leaves to
others: the access semantics (position, GN/GNP, checkpoint) belong to `data-authorizations`, the two GSAM
databases (`PADFLDBD.DBD`, `PASFLDBD.DBD`) to `batch-jobs-ims-db2`, the files PAUDBUNL writes to D5.
Paths below are under `legacy/app/app-authorization-ims-db2-mq/`.

## Tables (migration `V6__ims_database_dbpautp0.sql`, schema `authorizations`)

| Segment | DBD | Table | Key | Columns |
|---|---|---|---|---|
| PAUTSUM0, root, 100 bytes | `ims/DBPAUTP0.dbd:28-32` | `pautsum0` | `accntid` (ACCNTID, bytes 1-6), primary key named `pautindx` | CIPAUSMY (`cpy/CIPAUSMY.cpy:19-31`) |
| PAUTDTL1, child of PAUTSUM0, 200 bytes | `ims/DBPAUTP0.dbd:36-37` | `pautdtl1` | `accntid` (parent) + `paut9cts` (PAUT9CTS, bytes 1-8) | CIPAUDTY (`cpy/CIPAUDTY.cpy:19-54`) |
| the index database DBPAUTX0 | `ims/DBPAUTX0.dbd:27-31` | the index `pautindx` of `pautsum0` | ACCNTID, unique | - |

The column map is `src/main/resources/dbpautp0.json` (the format of `tables.json`), the elementary fields of the
two copybooks as `data/layouts.json` reads them; `ImsRoundTripIT` compares them.

Rules whoever reads or writes these tables must keep (the loader's codec is `SegmentCodec`):

- **Sequence fields are bytes.** `accntid` and `paut9cts` hold the bytes of the sequence field and order as
  unsigned bytes, as IMS orders segments (the sample's roots are in that order, the last one with a key of six
  spaces, X'40', after X'00000000048C'). The copybook columns over the same bytes (`pa_acct_id`,
  `pa_auth_date_9c`, `pa_auth_time_9c`) must agree with them; the unloader refuses a row where they do not.
- **A numeric column is null when its bytes are not a value of its picture**, and those bytes are in
  `raw_numeric_bytes`, the fields concatenated in offset order. "Not a value" means: the codec of the shared core
  (cp037, `CompilerProfile.PROVISIONAL`) does not write the decoded value back as the same bytes (invalid packed
  data, a binary value beyond the picture, a non-preferred sign). In the sample this is one root only (record at
  offset 51508): six packed fields of spaces and two halfword counts of X'4040' = 16448, beyond PIC S9(04).
  Nothing is repaired: a program that reads that root must get those bytes.
- FILLER is kept in `filler_bytes` (as D16).
- Deleting a root deletes its children (`ON DELETE CASCADE`, as DL/I DLET; CBPAUP0C deletes a root whatever
  children remain, `cbl/CBPAUP0C.cbl:156-157`, `:335`).
- `unload_bytes` is for the unloader only; it is NULL for a segment inserted after the load, and the unloader
  stops on such a segment (the bytes of its unload record are not decided).

## The unload file

`data/EBCDIC/AWS.M2.CARDDEMO.IMSDATA.DBPAUTP0.dat` is the output of the HD reorganization unload
(`jcl/DBPAUTP0.jcl:7-19`: `DFSURGU0`, `RECFM=VB`), not of `UNLDPADB.JCL` (PAUDBUNL, which writes two flat files).
226 variable-length records with their record descriptor words: a header, 22 PAUTSUM0 records, 202 PAUTDTL1
records in hierarchical order, a statistics trailer.

| Offset in a segment record | Length | Content |
|---|---|---|
| 0 | 4 | record descriptor word: length, X'0000' |
| 4 | 1 | segment code: 1 PAUTSUM0, 2 PAUTDTL1 |
| 8 | 2 | length of the segment (100, 200) |
| 10 | 8 | segment name |
| 39 | 100 / 200 | the segment |
| 139 / 239 | 1 | one more byte (X'00' in every record of the sample) |

Bytes 5-7 and 11-38 other than those named are not interpreted (bytes 37-38 differ from segment to segment);
they and the last byte are kept per row in `unload_bytes`. The header and the trailer (segment code 0) are kept
as they are in `dbpautp0_unload_control`; the trailer's counts (22, 202, ...) are not recomputed, so an unload
after a change of the data writes the counts of the load.

`loader load` loads the file when `pautsum0` is empty; `loader unload DBPAUTP0 <file>` writes it back (roots in
`accntid` order, each followed by its children in `paut9cts` order, compared with `Comparators.bytes()`).

## PSBs: what each program sees (for `data-authorizations` and the IMS programs, who enforce them)

Every PSB has one database PCB on DBPAUTP0, `KEYLEN=14` (6 + 8), and sees both segments: PAUTSUM0 (`PARENT=0`)
and PAUTDTL1 (`PARENT=PAUTSUM0`).

| PSB | Source | PCB | PROCOPT | Other PCBs | Programs |
|---|---|---|---|---|---|
| PSBPAUTB | `ims/PSBPAUTB.psb:17-20` (CMPAT=YES) | PAUTBPCB | `AP` | - | PAUDBLOD (`jcl/LOADPADB.JCL:27`), CBPAUP0C (`jcl/CBPAUP0J.jcl:25`, `cbl/CBPAUP0C.cbl:80`), COPAUA0C (`cbl/COPAUA0C.cbl:82`), COPAUS0C (`cbl/COPAUS0C.cbl:75`), COPAUS1C (`cbl/COPAUS1C.cbl:76`) |
| PAUTBUNL | `ims/PAUTBUNL.PSB:18-21` | PAUTBPCB | `GOTP` | - | PAUDBUNL (`jcl/UNLDPADB.JCL:39`) |
| DLIGSAMP | `ims/DLIGSAMP.PSB:18-23` | PAUTBPCB | `GOTP` | GSAM `PASFLDBD` `LS`, GSAM `PADFLDBD` `LS` | DBUNLDGS (`jcl/UNLDGSAM.JCL:27`) |
| PSBPAUTL | `ims/PSBPAUTL.psb:17-20` (LANG=ASSEM) | PAUTLPCB | `L` | - | none: no program or JCL names it; the README calls it "Load PSB ... For online processing" (`README.md:104`, `:265`) |

PROCOPT letters, from IMS documentation (not verified by execution): A all calls (get, insert, replace, delete),
P path calls allowed, G get only, O read without integrity (no hold), T retry a read made invalid by another
update, L initial load, S sequential (GSAM). The online programs schedule PSBPAUTB with `EXEC DLI SCHD`; COPAUS2C
has no DL/I call, although its header says IMS (`cbl/COPAUS2C.cbl:4`).
