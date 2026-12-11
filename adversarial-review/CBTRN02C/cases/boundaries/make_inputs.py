"""Invented case of the adversarial review: the limits of the two tests of 1500-B-LOOKUP-ACCT (CBTRN02C.cbl:403-419)
and their order. Made from legacy records (EBCDIC, cp037). Offsets from data/layouts.json (CVTRA06Y):
DALYTRAN-AMT 132+11, DALYTRAN-ORIG-TS 278+26.
  record 1 (0-based 0, account 7, expiration 2024-12-13): DALYTRAN-ORIG-TS date set to 2024-12-13, equal to the
           expiration date: ACCT-EXPIRAION-DATE >= date holds, it posts.
  record 3 (0-based 2, account 5, limit 3819.00): DALYTRAN-AMT set to +99999.00 (over the limit) and the date to
           2099-12-31 (after the expiration): both tests fail; the second (103) is the one written.
  record 5 (0-based 4, account 46, limit 7007.00, cycle credit and debit 0): DALYTRAN-AMT set to +7007.00, so
           WS-TEMP-BAL equals the limit: ACCT-CREDIT-LIMIT >= WS-TEMP-BAL holds, it posts.
Run from the root of the clone: python3 <this file>"""
import os
here = os.path.dirname(os.path.abspath(__file__))
d = open('legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.DALYTRAN.PS', 'rb').read()
def zoned(digits, negative=False):
    b = bytearray(digits.encode('cp037')); b[-1] = (0xD0 if negative else 0xC0) | (b[-1] & 0x0F); return bytes(b)
r0 = bytearray(d[0:350]); r0[278:288] = '2024-12-13'.encode('cp037')
r2 = bytearray(d[700:1050]); r2[132:143] = zoned('00009999900'); r2[278:288] = '2099-12-31'.encode('cp037')
r4 = bytearray(d[1400:1750]); r4[132:143] = zoned('00000700700')
open(os.path.join(here, 'DALYTRAN'), 'wb').write(bytes(r0 + r2 + r4))
