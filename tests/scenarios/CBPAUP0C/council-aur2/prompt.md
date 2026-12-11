# Council: what IMS does in two places of CBPAUP0C, and what six scenarios should expect

You are asked to contest a proposed decision on the sources. You are in a read-only copy of a repository that
migrates AWS CardDemo (COBOL) to Java. Do not modify anything. Answer in English, with file:line citations for
every claim about this repository, and with the name of the IBM publication and topic for every claim about IMS.
If you can consult IBM's documentation on line, do, and quote the sentences; if you cannot, say so and separate
what you recall from what you verified.

## The program

`legacy/app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl` purges expired pending authorizations from an IMS
full-function database (HIDAM, `legacy/app/app-authorization-ims-db2-mq/ims/DBPAUTP0.dbd`). It is run as a BMP
(`legacy/app/app-authorization-ims-db2-mq/jcl/CBPAUP0J.jcl:24-25`: `PGM=DFSRRC00, PARM='BMP,CBPAUP0C,PSBPAUTB'`)
with PSB `legacy/app/app-authorization-ims-db2-mq/ims/PSBPAUTB.psb` (one DB PCB, PROCOPT=AP). It uses EXEC DLI
commands on one PCB:

- `GN SEGMENT(PAUTSUM0)` for the next root (lines about 219-240);
- `GNP SEGMENT(PAUTDTL1)` in a loop until GE or GB (about 248-270);
- `DLET SEGMENT(PAUTDTL1)` for an expired child (about 303-320);
- after the GNP loop ended on GE, `DLET SEGMENT(PAUTSUM0) FROM(PENDING-AUTH-SUMMARY)` when the approved count is
  not positive (about 146-158, 328-346);
- `CHKP ID(WK-CHKPT-ID)` when a counter exceeds a frequency, then the loop goes on with the next `GN` (about
  160-169, 352-372).

## The two questions

**Q1.** Under IMS, what does the DLET of the root PAUTSUM0 answer when the command immediately before it on the
same PCB was a GNP for the child that answered GE (not found)? The agent that implemented the data access decided
(decision AU2 in `decision-log.md`): status DJ, because DLET and REPL act only on the segment obtained by the
immediately preceding successful Get command; the program then displays "AUTH SUMMARY DELETE FAILED :DJ" and takes
its abend path (`9999-ABEND`: RETURN-CODE 16, GOBACK). Is that right for EXEC DLI commands (which have no separate
hold forms) in a BMP? Consider also the case where the last GNP before the GE was successful and its child was
deleted by DLET, and the case of a root with no children at all (the only command after the GN is a GNP answering
GE).

**Q2.** Under IMS, after a successful `CHKP` issued by this BMP, where is the position of the DB PCB for a
full-function database? Decision AU3 says it is lost (reset to the start of the database), so the next unqualified
`GN SEGMENT(PAUTSUM0)` returns the first root again. If that is right, a run in which the periodic checkpoint is
taken, with nothing deleted, reads the same roots again, takes the checkpoint again, and never ends. Is that the
behaviour, or does a BMP keep its position across CHKP in this configuration? Does the answer depend on anything
visible in the JCL, the PSB or the DBD here (PROCOPT, HIDAM, the kind of checkpoint: this is a basic `CHKP ID(...)`,
not a symbolic checkpoint with areas)?

## What is at stake

Six scenarios in `tests/scenarios/CBPAUP0C/scenarios.json` (all labelled "not verified by execution", written from
the source by assuming a lenient IMS) expect otherwise:

- `delete-nonapproved-detail-and-zero-approved-summary`, `delete-summary-despite-unexpired-declined-child`,
  `debug-processing-across-two-summaries` expect the summary deleted after the GNP that answered GE;
- `checkpoint-frequency-is-an-alphanumeric-comparison`, `checkpoint-processing-counter-resets`,
  `checkpoint-display-frequency-and-counter-reset` expect the GN after CHKP to go on from where it was.

The rule of the migration: the behaviour of the legacy on the platform it runs on is the specification, oddities and
defects included; nothing is improved silently. The Java data access (`destination/authorizations/.../DliPcb.java`,
decisions AU2 and AU3) already follows IBM's documented rule.

## The proposed decision

1. Correct the three "delete summary" scenarios to: the DLET of PAUTSUM0 answers DJ, nothing is deleted by that
   command (the child deleted earlier stays deleted unless IMS backs it out: say which), the two DISPLAY lines of
   `6000-DELETE-AUTH-SUMMARY`, "CBPAUP0C ABENDING ...", return code 16, GOBACK without the final checkpoint and
   without the totals.
2. For the three checkpoint scenarios: if Q2 is "position lost" and the run cannot end, a scenario cannot state
   its expected end. Proposal: replace each with a scenario that the harness can check and that still shows the
   behaviour: the same data and parameters, the run bounded by a limit of DL/I calls stated in the scenario, the
   expected calls up to the limit showing the GN after the CHKP returning the first root again. If that is judged
   too far from what can be known without an IMS, the alternative is to mark the three as "cannot be set up" with
   this reason and to keep only the part of each that precedes the first periodic CHKP.

Contest this: (a) are AU2 and AU3 right, with what certainty, and what in IBM's documentation says so; (b) for the
abend in point 1, are changes made before the abend kept or backed out in a BMP that ends with GOBACK and return
code 16 after a pseudo-abend path that is just DISPLAY and GOBACK (no real ABEND call, no ROLB)? (c) which of the two
proposals for the checkpoint scenarios do you recommend, or what third way; (d) anything else in
`tests/scenarios/CBPAUP0C/scenarios.json` that the same two rules contradict and that the list of six misses.
