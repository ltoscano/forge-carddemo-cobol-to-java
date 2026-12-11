"""Input of CBTRN02C/xref-customer-differs: the shipped cross-reference (EBCDIC cp037, 50 records of 50 bytes)
with XREF-CUST-ID 9(09) (CVACT03Y, offset 16+9) of every record set to the id of another account that exists:
(XREF-ACCT-ID modulo 50) + 1. In the shipped file customer id and account id are equal in all 50 records, so a
program that read the account by XREF-CUST-ID instead of XREF-ACCT-ID (CBTRN02C.cbl:394) could not be told from
the right one (adversarial review, break 3 of CBTRN02C, issue #212). Every other input is the shipped one.
Run from the root of the repository: python3 references/cases/CBTRN02C/xref-customer-differs/make_inputs.py"""
import os
here = os.path.dirname(os.path.abspath(__file__))
d = bytearray(open('legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.CARDXREF.PS', 'rb').read())
for i in range(0, len(d), 50):
    acct = int(d[i + 25:i + 36].decode('cp037'))
    d[i + 16:i + 25] = ('%09d' % (acct % 50 + 1)).encode('cp037')
open(os.path.join(here, 'XREFFILE'), 'wb').write(bytes(d))
