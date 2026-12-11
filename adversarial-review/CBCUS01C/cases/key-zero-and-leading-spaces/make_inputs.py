"""Inputs of CBCUS01C/key-zero-and-leading-spaces, made from the shipped customer master (EBCDIC, cp037).
Offsets from legacy/app/cpy/CVCUS01Y.cpy: CUST-ID 0+9, CUST-FIRST-NAME 9+25, CUST-MIDDLE-NAME 34+25,
CUST-FICO-CREDIT-SCORE 329+3.
  a new first record, copy of record 1 with: CUST-ID 000000000 (zero, smallest key), first name '  Ann'
  (two leading spaces), middle name all spaces, FICO 000; then the 50 shipped records unchanged.
Run from the root of the clone: python3 <this folder>/make_inputs.py"""
import os
here = os.path.dirname(os.path.abspath(__file__))
d = open('legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.CUSTDATA.PS', 'rb').read()
r = bytearray(d[0:500])
r[0:9] = '000000000'.encode('cp037')
r[9:34] = '  Ann'.ljust(25).encode('cp037')
r[34:59] = (' ' * 25).encode('cp037')
r[329:332] = '000'.encode('cp037')
open(os.path.join(here, 'CUSTFILE'), 'wb').write(bytes(r) + d)
