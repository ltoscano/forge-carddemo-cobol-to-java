# TEST-NUMVAL-C and LOWER-CASE, computed by COBOL

What the reference runtime (GnuCOBOL 3.2, image `carddemo-cobol-reference:local`, the compiler options of
`destination/tools/cobol-reference/vectors.sh`) answers for `FUNCTION TEST-NUMVAL-C` and `FUNCTION LOWER-CASE`, the
two intrinsic functions COACTUPC uses that the shared core does not hold (decisions NW1-1, NW10-1), on the argument
shapes COACTUPC passes: the amounts typed and the amounts it shows (`+ZZZ,ZZZ,ZZZ.99`), signs before and after, `CR`
/ `DB`, currency sign, group commas, LOW-VALUES, invalid text. `LocalFunctionsTest` compares
`org.carddemo.accounts.online.LocalFunctions` with every line of `output.txt`.

- `FUNCS.cbl`: reads `inputs.txt` (fixed columns, described at the top of the program), applies the function, and
  displays the input line and the result.
- `inputs.txt`: the inputs.
- `output.txt`: the output of the command below, run on 2026-12-02 (standard error left out).

From `destination/`:

```bash
docker compose --profile tools run --rm -T -v "$PWD/accounts/src/test/resources/coactupc-functions:/fn" -w /fn \
  --entrypoint sh cobol-reference -c \
  'cobc -x -free -std=ibm -fbinary-truncate -fsign=EBCDIC -fdefault-colseq=EBCDIC -o /tmp/funcs FUNCS.cbl &&
   DD_INFILE=/fn/inputs.txt /tmp/funcs' 2>/dev/null > accounts/src/test/resources/coactupc-functions/output.txt
```

What the run showed beyond the forms of the Language Reference: the sign may follow the currency sign (`$-12` is
valid), a comma may end the integer part (`12,` is valid) but two commas in a row may not (`1,,2` is 3), `cr` in lower
case is not `CR` (`1cr` is 2).
