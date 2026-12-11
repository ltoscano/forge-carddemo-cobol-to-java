"""Inputs of CBTRN02C/validation-rejects, made from legacy records (EBCDIC, cp037).
Offsets from data/layouts.json: DALYTRAN-ID 0+16, DALYTRAN-CARD-NUM 262+16, DALYTRAN-ORIG-TS 278+26 (CVTRA06Y);
ACCT-ID 0+11 (CVACT01Y). Every other byte is kept.
  DALYTRAN record 1 (0-based 0): card number set to 16 zeros, a card that is not in the cross-reference -> reason 100
  DALYTRAN record 2 (1): unchanged; its card maps to account 00000000020, removed from ACCTFILE      -> reason 101
  DALYTRAN record 3 (2): DALYTRAN-ORIG-TS date set to 2099-12-31, after its account's expiration      -> reason 103
  DALYTRAN record 5 (4): unchanged, posts normally
  ACCTFILE: the shipped account master without the record of account 00000000020
Run from the root of the repository: python3 references/cases/CBTRN02C/validation-rejects/make_inputs.py"""
import os
here = os.path.dirname(os.path.abspath(__file__))
E = 'legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.'
d = open(E + 'DALYTRAN.PS', 'rb').read(); a = open(E + 'ACCTDATA.PS', 'rb').read()
rec = lambda data, n, i: bytearray(data[i * n:(i + 1) * n])
r0 = rec(d, 350, 0); r0[262:278] = '0000000000000000'.encode('cp037')
r1 = rec(d, 350, 1)
r2 = rec(d, 350, 2); r2[278:288] = '2099-12-31'.encode('cp037')
r4 = rec(d, 350, 4)
open(os.path.join(here, 'DALYTRAN'), 'wb').write(bytes(r0 + r1 + r2 + r4))
acct = b''.join(a[i:i + 300] for i in range(0, len(a), 300) if a[i:i + 11] != '00000000020'.encode('cp037'))
assert len(acct) == len(a) - 300
open(os.path.join(here, 'ACCTFILE'), 'wb').write(acct)
