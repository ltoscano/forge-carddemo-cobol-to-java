The reviewer is correct: the two scenarios’ SSN expectations should change. No files were changed.

1. **Values in the symbolic map at SEND**

   - **`first-entry`:** No commarea takes the initialization path at lines 880–886, then the fresh-entry branch sends the map at lines 964–973. `3100-SCREEN-INIT` moves LOW-VALUES to the entire output map at line 2669. Because `CDEMO-PGM-ENTER` is true, lines 2700–2702 skip the remaining value setup. Thus **ACTSSN1O, ACTSSN2O, ACTSSN3O contain three, two, and four null bytes**, respectively. This path does **not** execute `3201-SHOW-INITIAL-VALUES`. See [COACTUPC.cbl, initialization and branch](legacy/app/cbl/COACTUPC.cbl:880) and [screen setup, lines 2668–2725](legacy/app/cbl/COACTUPC.cbl:2668).

   - **`ssn-first-invalid-skips-rest`:** Receive processing retains `"12A"` for part one and puts LOW-VALUES into the cleared parts two and three (lines 1233–1251). The generic numeric edit rejects `"12A"` (lines 2137–2151). After its flag is copied at lines 2444–2445, the outer `IF FLG-EDIT-US-SSN-PART1-ISVALID` at line 2448 is false. Its scope includes parts two and three, ending at the period on line 2488, so their edits are skipped. The changes path selects `3203-SHOW-UPDATED-VALUES` (lines 2718–2720), which copies all three parts into the output fields at lines 2923–2925. Thus **ACTSSN1O contains `"12A"`; ACTSSN2O and ACTSSN3O contain two and four null bytes**. See [receive processing](legacy/app/cbl/COACTUPC.cbl:1233), [SSN edit, lines 2439–2488](legacy/app/cbl/COACTUPC.cbl:2439), and [output moves](legacy/app/cbl/COACTUPC.cbl:2923). The attribute copybook only substitutes `"*"` for a **blank flag**, so it does not replace these skipped parts’ nulls ([CSSETATY.cpy, lines 18–27](legacy/app/cpy/CSSETATY.cpy:18)).

2. **Yes, both use a full send with ERASE.** Lines 3594–3601 specify `SEND MAP`, `MAPSET`, `FROM(CACTUPAO)`, `CURSOR`, `ERASE`, and `FREEKB`, with neither `DATAONLY` nor `MAPONLY`. See [the SEND statement](legacy/app/cbl/COACTUPC.cbl:3594).

3. **Correct terminal values**

   The null-filled fields use the physical map’s INITIAL values: `"999"`, `"99"`, and `"9999"` ([COACTUP.bms, lines 264–284](legacy/app/bms/COACTUP.bms:264)).

```json
{
  "first-entry": {
    "ACTSSN1": "999",
    "ACTSSN2": "99",
    "ACTSSN3": "9999"
  },
  "ssn-first-invalid-skips-rest": {
    "ACTSSN1": "12A",
    "ACTSSN2": "99",
    "ACTSSN3": "9999"
  }
}
```

**No other existing expected value changes for this reason.** CURDATE and CURTIME are explicitly populated at lines 2684 and 2690. FKEYS already expects its INITIAL text padded to length 21; FKEY05 and FKEY12 have nonblank INITIAL text but no conflicting field-value expectations in these scenarios ([map definitions, lines 493–507](legacy/app/bms/COACTUP.bms:493)).
