"""Input of CBACT03C/one-record-largest-values: a file of one record, made from the first shipped record
(legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.CARDXREF.PS, EBCDIC cp037). Offsets from CVACT03Y (data/layouts.json):
XREF-CARD-NUM 0+16, XREF-CUST-ID 16+9 PIC 9(09), XREF-ACCT-ID 25+11 PIC 9(11), FILLER 36+14.
  XREF-CUST-ID set to 999999999 (largest of 9(09)); XREF-ACCT-ID set to 99999999999 (largest of 9(11)).
Every other byte is kept.
Run from the root of the repository: python3 adversarial-review/CBACT03C/cases/one-record-largest-values/make_inputs.py"""
import os
here = os.path.dirname(os.path.abspath(__file__))
d = open('legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.CARDXREF.PS', 'rb').read()
r = bytearray(d[0:50])
r[16:25] = '999999999'.encode('cp037')
r[25:36] = '99999999999'.encode('cp037')
open(os.path.join(here, 'XREFFILE'), 'wb').write(bytes(r))
