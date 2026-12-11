# A numeric commarea field that holds non-digits, computed by COBOL

What the reference runtime (GnuCOBOL 3.2, image `carddemo-cobol-reference:local`, the compiler options of
`destination/tools/cobol-reference/vectors.sh`) answers when a PIC 9(n) DISPLAY field of CARDDEMO-COMMAREA
(`legacy/app/cpy/COCOM01Y.cpy`: 9(01), 9(09), 9(11), 9(16)) holds digits, LOW-VALUES, spaces, or a mix (issue #98,
extending `issues/reviews/prog-COCRDLIC-pic9.cbl` of decision LR3). `CommareaNumericReferenceTest` compares
`org.carddemo.sharedcore.online.Commarea` (`comparisonValue`, `equalsNumber`, `is`, `isNumeric`, `moveToDisplay`,
`moveToPacked`, `moveToAlphanumeric`) with every line of `output.txt`.

- `PIC9.cbl`: reads `inputs.txt` (columns described at the top of the program), puts the bytes into the field through
  an X(n) REDEFINES, and displays the comparisons, the condition names, NUMERIC, COMPUTE, and three MOVEs.
- `inputs.txt`: the inputs; `~` stands for LOW-VALUE (X'00'), `_` for a space. A new input is a new line here, then
  the command below again.
- `output.txt`: the output of the command below, run on 2026-12-01 (standard error, which carries the line "program
  compiled against libxml" of the image, is left out).

Columns of `output.txt`, after the input: `= 0`, `= 1`, 88 VALUE 0, 88 VALUE 1 (9(01) only), NUMERIC, COMPUTE V = F,
`F = V`, MOVE to 9(n), MOVE to S9(n) COMP-3 (value, then its bytes in hexadecimal), MOVE to X(n).

From `destination/`:

```bash
docker run --rm -v "$PWD/shared-core/src/test/resources/commarea:/ca:ro" -w /ca --entrypoint sh \
  carddemo-cobol-reference:local -c \
  'cobc -x -free -std=ibm -fbinary-truncate -fsign=EBCDIC -fdefault-colseq=EBCDIC -o /tmp/pic9 PIC9.cbl &&
   DD_INFILE=/ca/inputs.txt /tmp/pic9' 2>/dev/null > shared-core/src/test/resources/commarea/output.txt
```

What the run showed:

- A comparison (`= 0`, `= 1`, an 88) reads each byte by its low half: LOW-VALUES and spaces are 0, `~~~~~~~~~~1` is 1,
  `1_2_3_4_5_6` is 10203040506. It agrees with LR3 (LOW-VALUES and spaces `= 0` TRUE, NUMERIC FALSE). z/OS is not
  executed; it is what PACK gives under NUMPROC(NOPFD) (decision S12).
- A MOVE to a PIC 9(n) field of the same length and a MOVE to a PIC X(n) field copy the bytes unchanged: LOW-VALUES
  stay LOW-VALUES.
- A MOVE to S9(n) COMP-3 packs the low halves, with a positive sign: LOW-VALUES and spaces give X'...0C'.
- COMPUTE reads a field whose last byte is X'00' otherwise than the comparison (column VAL: LOW-VALUES in 9(01) gives
  -10, in 9(11) -100000000000; column `F = V` FALSE on those lines), while it agrees on spaces and on X'00' before the
  last byte. No program of CardDemo computes with a field of COCOM01Y, so the shared core does not provide that
  reading; these lines are kept as a record of the runtime.
