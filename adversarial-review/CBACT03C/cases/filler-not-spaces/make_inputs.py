"""Input of CBACT03C/filler-not-spaces: the first three shipped records (EBCDIC cp037) whose FILLER X(14)
(CVACT03Y, offset 36+14) holds text instead of spaces:
  record 1: 'FILLER-TEXT-01'; record 2: 'ZZZZZZZZZZZZZZ'; record 3: unchanged (spaces).
DISPLAY CARD-XREF-RECORD (CBACT03C.cbl:78 and :96) shows the whole 50-byte group, FILLER included.
Run from the root of the repository: python3 adversarial-review/CBACT03C/cases/filler-not-spaces/make_inputs.py"""
import os
here = os.path.dirname(os.path.abspath(__file__))
d = open('legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.CARDXREF.PS', 'rb').read()
r1 = bytearray(d[0:50]); r1[36:50] = 'FILLER-TEXT-01'.encode('cp037')
r2 = bytearray(d[50:100]); r2[36:50] = 'ZZZZZZZZZZZZZZ'.encode('cp037')
open(os.path.join(here, 'XREFFILE'), 'wb').write(bytes(r1) + bytes(r2) + d[100:150])
