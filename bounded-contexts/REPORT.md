# Bounded contexts: report

*2026-11-28. Cards used: `program-cards/` (rebuilt 2026-11-28 after the extractor fix; check passed: 44 cards,
572 evidence references, 0 failures). Decisions applied: 2 aliases, 4 moves, 1 owner, 7 names.*

*This report describes the files on disk. The skill ran once (3 min 4 s, $1.09: `REPORT.md.metrics.json`) and
left seven points to the user; the user approved the suggested choices, the script and the cards were
corrected, and the partition was regenerated in the main session (not measured). The history is in
`diary-experiment-03.md`; every decision, with the options considered, is in `decision-log.md`.*

## 1. The partition

44 programs in 8 contexts, 12 interfaces of which 1 is a write, 4 stages, no cycle.

| Context | Programs | Families | Lines | Entities owned | Uses others (R/W) | Used by others (R/W) |
|---|---:|---|---:|---:|---|---|
| `accounts` | 7 | batch 3, online 3, subprogram 1 | 7559 | 8 | 1/0 | 5/1 |
| `authorizations` (provisional) | 8 | batch 4, online 4 | 4344 | 4 | 3/0 | 0/0 |
| `cards` | 5 | batch 2, online 3 | 4262 | 2 | 0/0 | 5/0 |
| `export-import` | 2 | batch 2 | 1069 | 7 | 5/0 | 0/0 |
| `no-shared-data` | 4 | batch 1, online 3 | 1161 | 0 | 0/0 | 0/0 |
| `transaction-types` | 3 | batch 1, online 2 | 4037 | 2 | 0/0 | 0/0 |
| `transactions` | 10 | batch 3, batch-not-run-by-any-jcl 1, online 5, subprogram 1 | 5716 | 17 | 2/1 | 1/0 |
| `users` | 5 | online 5 | 2027 | 1 | 0/0 | 0/0 |

**Order.**

1. `cards`; `no-shared-data`; `transaction-types`; `users` (four units that can start in parallel)
2. `accounts`
3. `authorizations`; `transactions`
4. `export-import`

A context of a later stage reads data of an earlier one; once the interface is agreed it can be built
against it, so the stages say what must be *defined* first, not what must be finished first.

**Interfaces.** 12 (`interfaces.md`): 11 reads and 1 write, `transactions` on the account master owned by
`accounts` (CBACT04C `CBACT04C.cbl:356`, CBTRN02C `CBTRN02C.cbl:554`, COBIL00C `COBIL00C.cbl:379`). The card
cross-reference, owned by `cards`, is read by four other contexts.

**Aliases recorded** (both are alternate-index paths over their base cluster):

| Name on the cards | Same data as | Evidence |
|---|---|---|
| `AWS.M2.CARDDEMO.CARDDATA.VSAM.AIX.PATH` (CARDAIX) | `AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS` | `legacy/app/jcl/CARDFILE.jcl:100-102`, `:83-84` |
| `AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX.PATH` (CXACAIX) | `AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS` | `legacy/app/jcl/XREFFILE.jcl:90-92`, `:72-73` |

Not aliased, for lack of proof: the DD names of CBTRN01C (no job runs it).

## 2. Decisions taken, for the user to review

Options, variants computed and reasons are in `decision-log.md` under the same ids. C1 to C10 approved by the user on
2026-11-28; S6 taken by the assistant by delegation, after a council with Codex.

| Id | Decision | Where applied |
|---|---|---|
| C1 | The card cross-reference (written by no program) belongs to `cards` | `decisions.json`, owners |
| C2 | CBACT04C (interest) moves to `transactions`: with C1 the cycle with `accounts` disappears | `decisions.json`, moves |
| C3 | The write on the account master stays an interface owned by `accounts` ("apply an amount to an account balance"); the contexts are not merged | to be written as a contract in the next step |
| C5 | CBTRN03C (transaction report) and CORPT00C (the screen that submits it) move to `transactions` | `decisions.json`, moves |
| C4, C6 | COBIL00C stays in `transactions`, statements (CBSTM03A/B) in `accounts` | none needed: the rules give it |
| C8 | `authorizations` (IMS) is accepted as one provisional context until the DL/I rule exists in the extractor | none needed |
| C9 | Readable context ids | `decisions.json`, names |
| C10 | Cards of CBIMPORT and CBTRN01C corrected before applying the decisions | extractor, builder, cards rebuilt |
| S6 (replaces C7) | CBTRN01C, which nothing starts, is migrated as a job without schedule in `transactions`; its dataset bindings are an assumption, to be written in its launch contract | `decisions.json`, moves |

**What the cards could not say that the grouping needed.**
- **CBIMPORT wrote 5 files the card did not show, and CBTRN01C opened 3**: fixed after the run (decisions
  C10, M6, M7); the cards were rebuilt and the files are now entities of their contexts. The DD `CARDOUT` of
  CBIMPORT is bound by no job (`CBIMPORT.jcl:33-49`) and stays unresolved on the card.
- **Data moved by utility steps** (SORT, IDCAMS REPRO): CBACT04C feeds the transaction master, CBTRN03C and
  CBSTM03B read copies of it. The cards cannot see it, so the interfaces understate how much batch depends on
  `tranfile`.
- **Two stores of transaction types**: the VSAM files TRANTYPE/TRANCATG (read by CBTRN03C) and the DB2 table
  TRANSACTION_TYPE (context `transaction_type`). Whether one is loaded from the other is not on the cards; no
  alias was recorded.
- **MQ queue names** are collapsed on the cards, so it is unknown whether COPAUA0C, COACCT01 and CODATE01 share
  queues.
- **IMS segments** (7 programs), and the DD names of CBTRN01C.

## 3. Commands

From the working directory:

```bash
python3 .claude/skills/program-cards/scripts/check_cards.py --cards program-cards \
    --deps program-cards/evidence/facts/deps.json --inventory program-cards/evidence/inventory.json \
    --legacy legacy --accepted program-cards/accepted-differences.json
python3 .claude/skills/bounded-contexts/scripts/partition.py --cards program-cards \
    --out bounded-contexts --decisions bounded-contexts/decisions.json
python3 .claude/skills/bounded-contexts/scripts/partition.py --cards program-cards \
    --out bounded-contexts --decisions bounded-contexts/decisions.json --verify
```

The aliases were found with `grep -rn -i -E "DEFINE +(PATH|ALTERNATEINDEX)|PATHENTRY|RELATE" legacy` and read
at the lines cited.

**To change a decision**, edit `bounded-contexts/decisions.json` (each entry needs a reason) and rerun the
second command, then `--verify`:

```json
{"aliases": [{"store": "<name on the cards>", "entity": "<entity>", "reason": "<path:line of the definition>"}],
 "moves":   [{"program": "CBACT04C", "context": "transactions", "reason": "..."}],
 "owners":  [{"entity": "<entity no program writes>", "context": "cards", "reason": "..."}],
 "names":   [{"context": "acctdat", "name": "accounts", "reason": "..."}]}
```

A move or an owner names the context by its current id (after any rename in `names`). Add a row to
`decision-log.md` for every change. Never edit `contexts.*` or
`interfaces.md` by hand: `--verify` fails on them.
