"""Input of CBACT03C/card-num-collation: three records whose keys XREF-CARD-NUM X(16) (CVACT03Y 0+16) mix digits,
an upper-case letter and a lower-case letter, so that their key order is not the same in EBCDIC and in ASCII.
Made from the first three shipped records (EBCDIC cp037), only the key changed:
  record 1: '0500024453765740'   (unchanged; EBCDIC X'F0', ASCII 0x30)
  record 2: 'A000000000000001'   (EBCDIC X'C1', ASCII 0x41)
  record 3: 'a000000000000001'   (EBCDIC X'81', ASCII 0x61)
Written in ASCII ascending order (0 < A < a). A first version written in EBCDIC ascending order (a < A < 0), the
order of the KSDS on z/OS, could not be loaded by the reference runner: its load utility writes the indexed file
in the native (ASCII) order of the run and stopped with status 21 (sequence error). On z/OS the program would
read these records in the order a, A, 0.
The program reads the KSDS sequentially from the first key (CBACT03C.cbl:29-33, :93).
Run from the root of the repository: python3 adversarial-review/CBACT03C/cases/card-num-collation/make_inputs.py"""
import os
here = os.path.dirname(os.path.abspath(__file__))
d = open('legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.CARDXREF.PS', 'rb').read()
r2 = bytearray(d[50:100]); r2[0:16] = 'A000000000000001'.encode('cp037')
r3 = bytearray(d[100:150]); r3[0:16] = 'a000000000000001'.encode('cp037')
open(os.path.join(here, 'XREFFILE'), 'wb').write(d[0:50] + bytes(r2) + bytes(r3))
