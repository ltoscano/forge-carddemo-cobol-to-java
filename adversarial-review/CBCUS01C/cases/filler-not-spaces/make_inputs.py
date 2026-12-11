"""Inputs of CBCUS01C/filler-not-spaces, made from the first two records of the customer master (EBCDIC, cp037).
Offsets from legacy/app/cpy/CVCUS01Y.cpy: FILLER X(168) at 332. Every other byte is kept.
  record 1: FILLER starts with 'NOTE 123' (the rest stays spaces)
  record 2: FILLER all character zeros '0'
  The program DISPLAYs CUSTOMER-RECORD, FILLER included (CBCUS01C.cbl:78, 96).
Run from the root of the clone: python3 <this folder>/make_inputs.py"""
import os
here = os.path.dirname(os.path.abspath(__file__))
d = open('legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.CUSTDATA.PS', 'rb').read()
r1 = bytearray(d[0:500]); r1[332:340] = 'NOTE 123'.encode('cp037')
r2 = bytearray(d[500:1000]); r2[332:500] = ('0' * 168).encode('cp037')
open(os.path.join(here, 'CUSTFILE'), 'wb').write(bytes(r1) + bytes(r2))
