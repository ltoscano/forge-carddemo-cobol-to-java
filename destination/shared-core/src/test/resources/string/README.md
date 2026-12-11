# The STRING statement, computed by COBOL

What the reference runtime (GnuCOBOL 3.2, image `carddemo-cobol-reference:local`, the compiler options of
`destination/tools/cobol-reference/vectors.sh`) leaves after a `STRING` statement, in the shapes the legacy writes it
(issue #120): `DELIMITED BY SIZE`, `SPACE`, `SPACES`, a literal (`'  '`, `'*'`, `','`), one phrase shared by several
items, `WITH POINTER`, numeric DISPLAY and numeric-edited sending items. `StringStatementTest` compares
`org.carddemo.sharedcore.codec.StringStatement` with every line of `output.txt`.

- `STRINGS.cbl`: reads `inputs.txt` (fixed columns, described at the top of the program), applies the statement of
  the shape the line names, and displays the input line, the receiving field after the statement, the pointer and the
  overflow condition.
- `inputs.txt`: the inputs. A new input is a new line here, then the command below again.
- `output.txt`: the output of the command below, run on 2026-12-02 (standard error, which carries the line "program
  compiled against libxml" of the image, is left out).

From `destination/`:

```bash
docker compose --profile tools run --rm -T -v "$PWD/shared-core/src/test/resources/string:/st" -w /st \
  --entrypoint sh cobol-reference -c \
  'cobc -x -free -std=ibm -fbinary-truncate -fsign=EBCDIC -fdefault-colseq=EBCDIC -o /tmp/strings STRINGS.cbl &&
   DD_INFILE=/st/inputs.txt /tmp/strings' 2>/dev/null > shared-core/src/test/resources/string/output.txt
```

What the run showed:

- An item that starts with its delimiter sends nothing; an item that does not hold it is sent whole.
- The receiving field is written from position 1 (or the pointer); what is not written keeps what it held.
- A text longer than the field: the field holds what fitted, the overflow condition occurs, and with POINTER the
  pointer is the length of the field plus 1. A field filled exactly, with only empty items after it (an item that
  starts with its delimiter), is not an overflow; filled exactly with one more character to send, it is.
- A starting pointer of 0, -1 or the length plus 1: nothing is written, the pointer keeps its value, overflow.
- Without ON OVERFLOW (shape 6, as `COPAUA0C.cbl:722-731`) the field and the pointer are the same as with it.
- A numeric DISPLAY item is sent as its digits (`PIC 9(8)`: `00000013`), a numeric-edited one as its edited
  characters (`-zzzzzzzzz9.99`: `-        12.50`).
