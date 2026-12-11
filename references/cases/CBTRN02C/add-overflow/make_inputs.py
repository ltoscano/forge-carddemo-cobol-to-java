"""Invented case of the adversarial review: ADD without ON SIZE ERROR into a field too small for the sum.
TRAN-CAT-BAL S9(09)V99 (ADD at CBTRN02C.cbl:510/:527), ACCT-CURR-BAL and ACCT-CURR-CYC-CREDIT S9(10)V99 (ADD at
CBTRN02C.cbl:546/:548). Made from legacy records (EBCDIC, cp037). Offsets from data/layouts.json: ACCT-ID 0+11,
ACCT-CURR-BAL 12+12, ACCT-CURR-CYC-CREDIT 78+12 (CVACT01Y); TRAN-CAT-BAL 17+11 (CVTRA01Y).
  DALYTRAN: shipped records 1 and 5 (0-based 0 and 4), unchanged: account 7 (+504.77) and account 46 (+454.66),
            both type 01 category 0001.
  ACCTFILE: account 00000000007 ACCT-CURR-BAL set to +9999999999.00; account 00000000046 ACCT-CURR-CYC-CREDIT set to
            +9999999999.00 (WS-TEMP-BAL then keeps 453.66 of 10000000453.66, under the limit, so it posts).
  TCATBALF: record 00000000007/01/0001 TRAN-CAT-BAL set to +999999999.00.
Run from the root of the clone: python3 <this file>"""
import os
here = os.path.dirname(os.path.abspath(__file__))
E = 'legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.'
d = open(E + 'DALYTRAN.PS', 'rb').read(); a = bytearray(open(E + 'ACCTDATA.PS', 'rb').read())
t = bytearray(open(E + 'TCATBALF.PS', 'rb').read())
def zoned(digits, negative=False):
    b = bytearray(digits.encode('cp037')); b[-1] = (0xD0 if negative else 0xC0) | (b[-1] & 0x0F); return bytes(b)
def acct(n):
    return next(i for i in range(0, len(a), 300) if a[i:i + 11] == n.encode('cp037'))
open(os.path.join(here, 'DALYTRAN'), 'wb').write(d[0:350] + d[1400:1750])
i = acct('00000000007'); a[i + 12:i + 24] = zoned('999999999900')
i = acct('00000000046'); a[i + 78:i + 90] = zoned('999999999900')
open(os.path.join(here, 'ACCTFILE'), 'wb').write(bytes(a))
j = next(j for j in range(0, len(t), 50) if t[j:j + 17] == '00000000007010001'.encode('cp037'))
t[j + 17:j + 28] = zoned('99999999900')
open(os.path.join(here, 'TCATBALF'), 'wb').write(bytes(t))
