"""Input of CBACT04C/unknown-account, made from legacy records (EBCDIC, cp037).
Offsets from data/layouts.json: TRANCAT-ACCT-ID 0+11 (CVTRA01Y, the first part of the 17-byte key). Other bytes kept.
  TCATBALF: the first two shipped records, then a copy of the last shipped record with the account id set to
            99999999999, which is not in the account master (keys stay in ascending order)
Run from the root of the repository: python3 references/cases/CBACT04C/unknown-account/make_inputs.py"""
import os
here = os.path.dirname(os.path.abspath(__file__))
t = open('legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.TCATBALF.PS', 'rb').read()
a = open('legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.ACCTDATA.PS', 'rb').read()
new = '99999999999'.encode('cp037')
assert all(a[i:i + 11] != new for i in range(0, len(a), 300))
last = bytearray(t[-50:]); last[0:11] = new
open(os.path.join(here, 'TCATBALF'), 'wb').write(t[:100] + bytes(last))
print('3 records, the last for account 99999999999')
