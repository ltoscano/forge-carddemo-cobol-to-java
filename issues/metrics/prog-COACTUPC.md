# prog-COACTUPC (#28): first run, stopped before translating

The agent read the issue, the module, the shared core, the source and its copybooks, and the scenarios. It stopped at
step 2 and wrote no code.

**Why it stopped.** COACTUPC calls CSUTLDTC through the copybook CSUTLDPY:

- `COACTUPC.cbl:4232` copies `CSUTLDPY`;
- `CSUTLDPY.cpy:293` does `CALL 'CSUTLDTC'`;
- the call is reached by the four date edits of `1200-EDIT-MAP-INPUTS` (`COACTUPC.cbl:1480, 1492, 1505, 1536`).

CSUTLDTC is translated in `destination/transactions` (`org.carddemo.transactions.programs.Csutldtc`, outside the `api`
package). `accounts` may not use it:

- `context-api-only` forbids it;
- `module-boundaries` forbids it: there is no `accounts -> transactions` edge in `contexts.json`.

The issue and the program card list no call, because the inventory does not read the CALLs inside copybooks.

**Options.** The comment on #28 gives three. The recommended one is a shared unit that moves `Csutldtc` and `Ceedays` to
the shared core.

**For whoever resumes.** Present and checked:

- `SymbolicMap.csSetAty`;
- `Functions` (NUMVAL, NUMVAL-C, TEST-NUMVAL, INTEGER-OF-DATE, TRIM, LENGTH, UPPER-CASE);
- `AccountFiles.acctData` and `custData`;
- `CardCrossReferences.readFirstByAccountId`.

To write in the module (one user each, NW1-1, NW10-1):

- TEST-NUMVAL-C and LOWER-CASE;
- the date edits of CSUTLDPY/CSUTLDWY;
- the CSLKPCDY lookup tables.

Points of the source to keep in mind:

- `ACUP-NEW-*-X` of the five amounts are X(15) in WS-MISC-STORAGE (`:412-416`), not the X(12) commarea fields.
- `EDIT-DATE-LE-EXIT` is followed by `SET WS-EDIT-DATE-IS-VALID` (`CSUTLDPY.cpy:327-330`), so a severity from CSUTLDTC sets the message but leaves the date flags valid (scenario `date-helper-error-flags-cleared`).
- The scenarios name commarea redefines and groups (`ACUP-NEW-CURR-BAL-N`, `ACUP-NEW-OPEN-DATE`, `ACUP-NEW-CUST-SSN`, ...).
