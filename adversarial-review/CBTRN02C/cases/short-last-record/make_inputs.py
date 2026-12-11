"""Invented case of the adversarial review: a daily transaction file that ends inside a record (its length is not a
multiple of 350), so that the last READ of 1000-DALYTRAN-GET-NEXT (CBTRN02C.cbl:346) gets a status that is neither
'00' nor '10'. Made from legacy records (EBCDIC, cp037).
  DALYTRAN: shipped records 1 and 5 (0-based 0 and 4), whole, then the first 100 bytes of record 3 (0-based 2).
Run from the root of the clone: python3 <this file>"""
import os
here = os.path.dirname(os.path.abspath(__file__))
d = open('legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.DALYTRAN.PS', 'rb').read()
open(os.path.join(here, 'DALYTRAN'), 'wb').write(d[0:350] + d[1400:1750] + d[700:800])
