"""Inputs of CBCUS01C/one-record-largest-key, made from legacy record 1 of the customer master (EBCDIC, cp037).
Offsets from legacy/app/cpy/CVCUS01Y.cpy: CUST-ID 0+9, CUST-ADDR-COUNTRY-CD 236+3, CUST-SSN 279+9,
CUST-PRI-CARD-HOLDER-IND 328+1, CUST-FICO-CREDIT-SCORE 329+3. Every other byte is kept.
  the file holds one record: CUST-ID 999999999 (largest of 9(09)), country 'CAN', SSN 000000000 (zero),
  indicator 'N', FICO 999 (largest of 9(03)); none of these values is in the shipped data.
Run from the root of the clone: python3 <this folder>/make_inputs.py"""
import os
here = os.path.dirname(os.path.abspath(__file__))
d = open('legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.CUSTDATA.PS', 'rb').read()
r = bytearray(d[0:500])
r[0:9] = '999999999'.encode('cp037')
r[236:239] = 'CAN'.encode('cp037')
r[279:288] = '000000000'.encode('cp037')
r[328:329] = 'N'.encode('cp037')
r[329:332] = '999'.encode('cp037')
open(os.path.join(here, 'CUSTFILE'), 'wb').write(bytes(r))
