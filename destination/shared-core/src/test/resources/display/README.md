# DISPLAY of numeric items, computed by COBOL

What the reference runtime (GnuCOBOL 3.2, image `carddemo-cobol-reference:local`, the compiler options of
`destination/tools/cobol-reference/vectors.sh`) writes when a DISPLAY names a numeric item, for the forms the online
programs display (issue #108): above all `DISPLAY 'RESP:' WS-RESP-CD 'REAS:' WS-REAS-CD`, both PIC S9(09) COMP
(`legacy/app/cbl/COBIL00C.cbl:366`, and in seven more programs), and, around it, the other pictures and usages of
the legacy (binary halfword and fullword, signed and not; zoned; packed). `DisplayReferenceTest` compares
`org.carddemo.sharedcore.online.Display` with every line of `output.txt`.

- `DISPLAY.cbl`: reads `inputs.txt` (kind of item in columns 1-14, value from column 16), moves the value to an item of
  that kind, and displays the input and the item between brackets. The kind `RESP-REAS` runs the statement of the
  eight programs with both items set to the value.
- `inputs.txt`: the inputs. A new input is a new line here, then the command below again.
- `output.txt`: the output of the command below, run on 2026-12-01 (standard error, which carries the line "program
  compiled against libxml" of the image, is left out).

From `destination/`:

```bash
docker run --rm -v "$PWD/shared-core/src/test/resources/display:/dp:ro" -w /dp --entrypoint sh \
  carddemo-cobol-reference:local -c \
  'cobc -x -free -std=ibm -fbinary-truncate -fsign=EBCDIC -fdefault-colseq=EBCDIC -o /tmp/display DISPLAY.cbl &&
   DD_INFILE=/dp/inputs.txt /tmp/display' 2>/dev/null > shared-core/src/test/resources/display/output.txt
```

What the run showed:

- Every digit is shown, with leading zeros, and no decimal point (`S9(10)V99` with 1234.5 shows `000000123450+`).
- A signed item shows its sign, `+` for zero and positive values. USAGE DISPLAY puts it after the digits
  (`000000013+`), COMP and COMP-3 before (`+0000000013`). An unsigned item shows no sign.
- COMP-3 and DISPLAY show the digits of the picture. COMP shows the digits its storage can hold: 5 for a halfword
  (PIC 9(1) to 9(4)), 10 for a fullword (9(5) to 9(9)); so `WS-RESP-CD` with 13 shows `+0000000013`, and the line of
  the eight programs is `RESP:+0000000013REAS:+0000000000`.
- A value moved to an unsigned item loses its sign (`9(09) COMP` with -42 shows `0000000042`): that is the MOVE, not
  the DISPLAY.

z/OS is not executed. Enterprise COBOL converts a binary or packed item to a zoned decimal of the picture's digits for
DISPLAY and may show the sign as an overpunch of the last digit; the reference runtime is the oracle of this project,
and no scenario compares what an online program displays (it goes to the region's output, decision CD5).
