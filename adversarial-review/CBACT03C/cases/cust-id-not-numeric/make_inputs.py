"""Input of CBACT03C/cust-id-not-numeric: the first two shipped records (EBCDIC cp037); in record 1 the
XREF-CUST-ID PIC 9(09) (CVACT03Y 16+9) holds spaces, a value the program does not expect but never tests:
it only DISPLAYs the group (CBACT03C.cbl:78, :96). Record 2 unchanged.
Run from the root of the repository: python3 adversarial-review/CBACT03C/cases/cust-id-not-numeric/make_inputs.py"""
import os
here = os.path.dirname(os.path.abspath(__file__))
d = open('legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.CARDXREF.PS', 'rb').read()
r1 = bytearray(d[0:50]); r1[16:25] = b'\x40' * 9
open(os.path.join(here, 'XREFFILE'), 'wb').write(bytes(r1) + d[50:100])
