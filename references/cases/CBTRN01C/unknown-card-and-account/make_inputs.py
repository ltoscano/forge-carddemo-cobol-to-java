"""Inputs of CBTRN01C/unknown-card-and-account, made from legacy records (EBCDIC, cp037).
Offsets from data/layouts.json: DALYTRAN-CARD-NUM 262+16 (CVTRA06Y); ACCT-ID 0+11 (CVACT01Y). Every other byte is kept.
  DALYTRAN record 1 (0-based 0): card number set to 16 zeros, not in the cross-reference
  DALYTRAN record 2 (1): unchanged; its card maps to account 00000000020, removed from ACCTFILE
  DALYTRAN record 3 (2): unchanged, found everywhere
  ACCTFILE: the shipped account master without the record of account 00000000020
Run from the root of the repository: python3 references/cases/CBTRN01C/unknown-card-and-account/make_inputs.py"""
import os
here = os.path.dirname(os.path.abspath(__file__))
E = 'legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.'
d = open(E + 'DALYTRAN.PS', 'rb').read(); a = open(E + 'ACCTDATA.PS', 'rb').read()
r0 = bytearray(d[0:350]); r0[262:278] = '0000000000000000'.encode('cp037')
open(os.path.join(here, 'DALYTRAN'), 'wb').write(bytes(r0) + d[350:1050])
acct = b''.join(a[i:i + 300] for i in range(0, len(a), 300) if a[i:i + 11] != '00000000020'.encode('cp037'))
assert len(acct) == len(a) - 300
open(os.path.join(here, 'ACCTFILE'), 'wb').write(acct)
