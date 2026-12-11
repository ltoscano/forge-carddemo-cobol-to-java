"""Invented case of the adversarial review: WS-TEMP-BAL PIC S9(09)V99 (CBTRN02C.cbl:187) receives a sum larger than
its picture (COMPUTE at CBTRN02C.cbl:403-405, no ON SIZE ERROR). Made from legacy records (EBCDIC, cp037).
Offsets from data/layouts.json: ACCT-ID 0+11, ACCT-CURR-CYC-CREDIT 78+12 (CVACT01Y).
  DALYTRAN: shipped records 1 and 5 (0-based 0 and 4), unchanged: card of account 7 (+504.77, limit 2065.00) and
            card of account 46 (+454.66), the control.
  ACCTFILE: the shipped master with ACCT-CURR-CYC-CREDIT of account 00000000007 set to +1000000000.00, so that
            credit - debit + amount = 1000000504.77, ten integer digits; kept to nine it is 504.77, under the limit.
Run from the root of the clone: python3 <this file>"""
import os
here = os.path.dirname(os.path.abspath(__file__))
E = 'legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.'
d = open(E + 'DALYTRAN.PS', 'rb').read(); a = bytearray(open(E + 'ACCTDATA.PS', 'rb').read())
def zoned(digits, negative=False):  # signed zoned decimal, sign overpunched on the last byte (EBCDIC)
    b = bytearray(digits.encode('cp037')); b[-1] = (0xD0 if negative else 0xC0) | (b[-1] & 0x0F); return bytes(b)
open(os.path.join(here, 'DALYTRAN'), 'wb').write(d[0:350] + d[1400:1750])
i = next(i for i in range(0, len(a), 300) if a[i:i + 11] == '00000000007'.encode('cp037'))
a[i + 78:i + 90] = zoned('100000000000')
open(os.path.join(here, 'ACCTFILE'), 'wb').write(bytes(a))
