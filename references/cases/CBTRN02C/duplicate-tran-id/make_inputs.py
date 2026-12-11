"""Inputs of CBTRN02C/duplicate-tran-id, made from legacy records (EBCDIC, cp037).
DALYTRAN-ID is at offset 0, length 16 (CVTRA06Y, data/layouts.json). Every other byte is kept.
  DALYTRAN record 1 (0-based 0): unchanged, posts normally
  DALYTRAN record 2: record 3 of the shipped file (0-based 2) with DALYTRAN-ID set to the id of record 1,
                     so that the WRITE of the transaction master finds the key already there
Run from the root of the repository: python3 references/cases/CBTRN02C/duplicate-tran-id/make_inputs.py"""
import os
here = os.path.dirname(os.path.abspath(__file__))
d = open('legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.DALYTRAN.PS', 'rb').read()
r0 = bytearray(d[0:350]); r2 = bytearray(d[700:1050]); r2[0:16] = r0[0:16]
open(os.path.join(here, 'DALYTRAN'), 'wb').write(bytes(r0 + r2))
