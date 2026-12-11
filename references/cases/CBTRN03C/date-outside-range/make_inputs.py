"""Inputs of CBTRN03C/date-outside-range, made from the TRANFILE of CBTRN03C/tranrept-chain (itself rebuilt from legacy-data
outputs, see its make_inputs.py). Offsets from data/layouts.json (CVTRA05Y): TRAN-TYPE-CD 16+2, TRAN-CAT-CD 18+4,
TRAN-CARD-NUM 262+16, TRAN-PROC-TS 304+26. Every other byte is kept.
  the first three records; the third gets TRAN-PROC-TS date 2022-07-07, the day after the end of the report
  range (the job's SORT would have dropped it; CBTRN03C has its own test, CBTRN03C.cbl:173-178)
Run from the root of the repository: python3 references/cases/CBTRN03C/date-outside-range/make_inputs.py"""
import os
here = os.path.dirname(os.path.abspath(__file__))
src = open(os.path.join(here, '..', 'tranrept-chain', 'TRANFILE'), 'rb').read()
r = [bytearray(src[i:i + 350]) for i in range(0, 3 * 350, 350)]
r[2][304:314] = '2022-07-07'.encode('cp037')
open(os.path.join(here, 'TRANFILE'), 'wb').write(b''.join(bytes(x) for x in r))
