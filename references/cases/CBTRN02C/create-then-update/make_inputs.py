"""Invented case of the adversarial review: a category balance created in this run and then found by the next
transaction of the same key (2700-A-CREATE-TCATBAL-REC then 2700-B-UPDATE-TCATBAL-REC, CBTRN02C.cbl:503-542), with
the create as the very first transaction, before any READ INTO has filled TRAN-CAT-BAL-RECORD (its FILLER).
Made from legacy records (EBCDIC, cp037). Offsets from data/layouts.json (CVTRA06Y): DALYTRAN-ID 0+16,
DALYTRAN-AMT 132+11.
  record 1: shipped record 2 (0-based 1), type 03 category 0001, account 20, -919.00: key 00000000020/03/0001 is
            not in TCATBALF, so it is created.
  record 2: the same record with DALYTRAN-ID set to 9999999999999999 and DALYTRAN-AMT to -100.00: it finds the
            record just created and rewrites it.
  record 3: shipped record 1 (0-based 0), unchanged, type 01, account 7: found and rewritten.
Run from the root of the clone: python3 <this file>"""
import os
here = os.path.dirname(os.path.abspath(__file__))
d = open('legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.DALYTRAN.PS', 'rb').read()
def zoned(digits, negative=False):
    b = bytearray(digits.encode('cp037')); b[-1] = (0xD0 if negative else 0xC0) | (b[-1] & 0x0F); return bytes(b)
r1 = bytearray(d[350:700])
r1b = bytearray(r1); r1b[0:16] = '9999999999999999'.encode('cp037'); r1b[132:143] = zoned('00000010000', True)
open(os.path.join(here, 'DALYTRAN'), 'wb').write(bytes(r1 + r1b + d[0:350]))
