"""Input of CBACT02C/filler-not-spaces: the first three shipped records (EBCDIC cp037) whose FILLER X(59)
(CVACT02Y, offset 91+59) holds text instead of spaces:
  record 1: 'FILLER-TEXT-' followed by digits; record 2: all 'Z'; record 3: unchanged (spaces).
DISPLAY CARD-RECORD (CBACT02C.cbl:78) shows the whole 150-byte group, FILLER included.
Same construction as CBACT03C/filler-not-spaces (adversarial review, issue #205).
Run from the root of the repository: python3 references/cases/CBACT02C/filler-not-spaces/make_inputs.py"""
import os
here = os.path.dirname(os.path.abspath(__file__))
d = open('legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.CARDDATA.PS', 'rb').read()
L, O, N = 150, 91, 59
r1 = bytearray(d[0:L]); r1[O:O + N] = ('FILLER-TEXT-' + '0123456789' * 20)[:N].encode('cp037')
r2 = bytearray(d[L:2 * L]); r2[O:O + N] = ('Z' * N).encode('cp037')
open(os.path.join(here, 'CARDFILE'), 'wb').write(bytes(r1) + bytes(r2) + d[2 * L:3 * L])
