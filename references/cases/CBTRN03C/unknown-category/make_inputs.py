"""Inputs of CBTRN03C/unknown-category, made from the TRANFILE of CBTRN03C/tranrept-chain (itself rebuilt from legacy-data
outputs, see its make_inputs.py). Offsets from data/layouts.json (CVTRA05Y): TRAN-TYPE-CD 16+2, TRAN-CAT-CD 18+4,
TRAN-CARD-NUM 262+16, TRAN-PROC-TS 304+26. Every other byte is kept.
  the first three records; the second gets category 9999, so key 01+9999 is not in TRANCATG
Run from the root of the repository: python3 references/cases/CBTRN03C/unknown-category/make_inputs.py"""
import os
here = os.path.dirname(os.path.abspath(__file__))
src = open(os.path.join(here, '..', 'tranrept-chain', 'TRANFILE'), 'rb').read()
r = [bytearray(src[i:i + 350]) for i in range(0, 3 * 350, 350)]
r[1][18:22] = '9999'.encode('cp037')
open(os.path.join(here, 'TRANFILE'), 'wb').write(b''.join(bytes(x) for x in r))
