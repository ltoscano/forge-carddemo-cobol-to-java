"""Invented case of the adversarial review: an empty daily transaction file (0 bytes): the first READ is at end,
nothing is processed, the counts are zero and RETURN-CODE stays 0 (CBTRN02C.cbl:193-234).
Run from the root of the clone: python3 <this file>"""
import os
here = os.path.dirname(os.path.abspath(__file__))
open(os.path.join(here, 'DALYTRAN'), 'wb').write(b'')
