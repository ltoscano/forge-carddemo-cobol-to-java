# Intrinsic functions, computed by COBOL

What the reference runtime (GnuCOBOL 3.2, image `carddemo-cobol-reference:local`, the compiler options of
`destination/tools/cobol-reference/vectors.sh`) answers for `FUNCTION TRIM`, `LENGTH`, `NUMVAL` and `NUMVAL-C` on
the argument shapes the online programs pass (issue #85): blanks, signs before and after, `CR` / `DB`, decimal
point, currency sign, group commas, LOW-VALUES, invalid text; and, since issue #141, for `TEST-NUMVAL` (function
code `TESTNUMV`), `INTEGER-OF-DATE` (`INTOFDAT`), `DATE-OF-INTEGER` (`DATOFINT`) and the expression of
`CORPT00C.cbl:229-230`, `DATE-OF-INTEGER(INTEGER-OF-DATE(date) - 1)` (`PREVDAY`). `FunctionsReferenceTest` compares
`org.carddemo.sharedcore.codec.Functions` with every line of `output.txt`.

- `FUNCS.cbl`: reads `inputs.txt` (fixed columns, described at the top of the program), applies the function, and
  displays the input line and the result.
- `inputs.txt`: the inputs. A new input is a new line here, then the command below again.
- `output.txt`: the output of the command below, run on 2026-11-30 and again on 2026-12-02 with the lines of issue
  #141 added at the end (the first 87 lines came out unchanged; standard error, which carries the line "program
  compiled against libxml" of the image, is left out).

From `destination/`:

```bash
docker compose --profile tools run --rm -T -v "$PWD/shared-core/src/test/resources/functions:/fn" -w /fn \
  --entrypoint sh cobol-reference -c \
  'cobc -x -free -std=ibm -fbinary-truncate -fsign=EBCDIC -fdefault-colseq=EBCDIC -o /tmp/funcs FUNCS.cbl &&
   DD_INFILE=/fn/inputs.txt /tmp/funcs' 2>/dev/null > shared-core/src/test/resources/functions/output.txt
```

What the run showed, beyond the valid forms:

- `NUMVAL` and `NUMVAL-C` read text that is not a valid number instead of refusing it: other characters are
  skipped (`12a` is 12, `1 2` is 12, `1,234` is 1234 for NUMVAL too, `abc` is 0), every `-` makes the value
  negative, a second decimal point is skipped (`1.2.3` is 1.23), `CR` or `DB` ends the reading. The two functions
  read every input of the file the same way. On z/OS the result for such text is undefined (Enterprise COBOL
  Language Reference, NUMVAL); the programs guard most uses (COACTUPC with TEST-NUMVAL-C, COTRTUPC and COTRN02C
  with a numeric test first), COPAUA0C:377 and CORPT00C:305-326 do not.
- `TRIM` of spaces only has length 0; LOW-VALUES are not trimmed.
- `LENGTHV`: `FUNCTION LENGTH(WS-ARG(1:WS-W))` answers 40, the length of the whole field, not WS-W; a separate
  check showed the same for a constant reference modification, `FUNCTION LENGTH(WS-ARG(1:10))`, while
  `LENGTH OF` and LENGTH of a field of 10 characters answer 10. On z/OS the length of a reference-modified argument is
  the length of the reference (Enterprise COBOL Language Reference, LENGTH; not verified by execution). No program
  applies LENGTH to a reference modification (they apply it to a field, or to FUNCTION TRIM of one, whose length is
  right), so `Functions.length` follows z/OS and the field case; the LENGTHV line is kept as a record of the runtime.
  TRIM itself takes the reference modification as written (`ab  cd` cut to 3 gives `ab`).

What the run of issue #141 showed:

- `TEST-NUMVAL` answers 0 for the forms of the NUMVAL argument (leading sign with spaces around it, digits with one
  decimal point, `1.` and `.5` included, trailing spaces, or with no leading sign a trailing `+`, `-`, `CR` or `DB`
  followed by spaces). Otherwise: the position of the first character in error (`A1` 1, `1A` 2, `1 2` 3, `1.2.3` 4,
  `+1-` 3, LOW-VALUES 1, `. ` 2: a space cannot follow a decimal point with no digit), or the length plus one when
  the argument ends before it is complete (two spaces 3, `-` 2, ` +.` 4, `1 C` 4). `CR` and `DB` are read in
  capitals only: `1cr` is 2, `1Cr` 3. Where the Enterprise COBOL Language Reference (TEST-NUMVAL) gives an answer,
  the run gives the same: `0 1` is 3 (its example of embedded spaces), spaces only and the incomplete ` +.` are the
  length plus one. The Language Reference does not say whether `cr` and `db` are accepted in lower case, and caps the
  digits at 18 under ARITH(COMPAT) (the position of the 19th digit): no input here has more than 13 digits, and no
  program passes more than 2 characters (`COTRTUPC.cbl:828`, `CSUTLDWY.cpy:16, 25`). z/OS is not executed.
- `INTEGER-OF-DATE` counts from 31 December 1600 (16010101 is 1, 99991231 is 3067671), as the Language Reference
  states under INTDATE(ANSI), the default. For an argument that is not a valid date (16001231, 20230229, 19000229,
  20231301, 20230100, 20230431, 00000000, 99999999, 16010100) the reference runtime answers 0 and goes on, setting
  the exception EC-ARGUMENT-FUNCTION (seen in a separate run with `FUNCTION EXCEPTION-STATUS`, which GnuCOBOL does
  not clear after a later valid call, so it is not displayed here). z/OS ends the run unit with IGZ0160S for an
  argument below 16010101 or above 99991231 (z/OS Language Environment runtime messages, IGZ0160S; not executed);
  for a month or day that does not exist inside that range no message was found. `Functions.integerOfDate` refuses
  every such argument (an exception), and `FunctionsReferenceTest` reads a result of 0 as "refused".
- `DATE-OF-INTEGER` is the inverse; outside 1-3067671 (0, 3067672, 9999999) the reference runtime answers 0, z/OS
  ends the run unit with IGZ0159S (not executed); `Functions.dateOfInteger` refuses it the same way.
- `PREVDAY`: the last day of every month from December 2022 to November 2025, of December 1999 and 1899, of
  February 1900, 2000 and 2100, and 16010101, as CORPT00C computes the end of the month before submitting its
  report job.
