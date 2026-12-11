"""Inputs of CBCUS01C/fico-not-numeric, made from the first two records of the customer master (EBCDIC, cp037).
Offsets from legacy/app/cpy/CVCUS01Y.cpy: CUST-FICO-CREDIT-SCORE 9(03) at 329. Every other byte is kept.
  record 1: FICO score '   ' (spaces: a value the program does not expect; it never tests it)
  record 2: unchanged
Run from the root of the clone: python3 <this folder>/make_inputs.py"""
import os
here = os.path.dirname(os.path.abspath(__file__))
d = open('legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.CUSTDATA.PS', 'rb').read()
r1 = bytearray(d[0:500]); r1[329:332] = '   '.encode('cp037')
open(os.path.join(here, 'CUSTFILE'), 'wb').write(bytes(r1) + d[500:1000])
