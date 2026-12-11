"""Inputs of CBTRN03C/unknown-card, made from the TRANFILE of CBTRN03C/tranrept-chain (itself rebuilt from legacy-data
outputs, see its make_inputs.py). Offsets from data/layouts.json (CVTRA05Y): TRAN-TYPE-CD 16+2, TRAN-CAT-CD 18+4,
TRAN-CARD-NUM 262+16, TRAN-PROC-TS 304+26. Every other byte is kept.
  the first three records; the second gets card number 16 zeros, not in the cross-reference (and a card
  change, so the program looks it up)
Run from the root of the repository: python3 references/cases/CBTRN03C/unknown-card/make_inputs.py"""
import os
here = os.path.dirname(os.path.abspath(__file__))
src = open(os.path.join(here, '..', 'tranrept-chain', 'TRANFILE'), 'rb').read()
r = [bytearray(src[i:i + 350]) for i in range(0, 3 * 350, 350)]
r[1][262:278] = '0000000000000000'.encode('cp037')
open(os.path.join(here, 'TRANFILE'), 'wb').write(b''.join(bytes(x) for x in r))
