"""Inputs of CBTRN03C/tranrept-chain: what job TRANREPT (legacy/app/jcl/TRANREPT.jcl) gives step STEP10R, rebuilt
from the transaction master that the legacy-data case CBTRN02C/posttran-step15 wrote (its outputs/TRANFILE, EBCDIC,
in key order). The steps before STEP10R are utilities, done here by this script:
  STEP05R (REPROC): REPRO of the master to a backup -> a copy, same records, same (key) order
  STEP05R (SORT):   INCLUDE COND=(TRAN-PROC-DT,GE,C'2022-01-01',AND,TRAN-PROC-DT,LE,C'2022-07-06') with
                    TRAN-PROC-DT = 305,10,CH; SORT FIELDS=(TRAN-CARD-NUM,A) with TRAN-CARD-NUM = 263,16,ZD
                    (SYMNAMES, TRANREPT.jcl:40-48). Python's sort is stable: records with the same card keep the
                    order of the backup (transaction id). DFSORT keeps it only with EQUALS (not in the job).
  DATEPARM:         one 80-byte line '2022-01-01 2022-07-06', the layout CORPT00C writes for this DD
                    (CORPT00C.cbl:116-121: start X(10), one space, end X(10), spaces) with the dates of the job
                    (TRANREPT.jcl:43-44).
Rerun only on purpose: CBTRN02C's TRANFILE differs from run to run in 2 bytes per record (declared volatile there).
Run from the root of the repository: python3 references/cases/CBTRN03C/tranrept-chain/make_inputs.py"""
import os
here = os.path.dirname(os.path.abspath(__file__))
src = open('references/cases/CBTRN02C/posttran-step15/outputs/TRANFILE', 'rb').read()
recs = [src[i:i + 350] for i in range(0, len(src), 350)]
lo, hi = '2022-01-01'.encode('cp037'), '2022-07-06'.encode('cp037')
inc = [r for r in recs if lo <= r[304:314] <= hi]          # CH compare on EBCDIC bytes, as DFSORT does
zd = lambda b: int(b.decode('cp037'))                       # the card numbers are unsigned digits
out = sorted(inc, key=lambda r: zd(r[262:278]))
open(os.path.join(here, 'TRANFILE'), 'wb').write(b''.join(out))
open(os.path.join(here, 'DATEPARM'), 'wb').write('2022-01-01 2022-07-06'.ljust(80).encode('cp037'))
print(f'{len(recs)} records in the master, {len(inc)} included, sorted by card number')
