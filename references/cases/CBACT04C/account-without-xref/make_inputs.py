"""Input of CBACT04C/account-without-xref, made from legacy records (EBCDIC, cp037).
Offsets from data/layouts.json: TRANCAT-ACCT-ID 0+11 (CVTRA01Y); XREF-ACCT-ID 25+11 (CVACT03Y). Other bytes kept.
  XREFFILE: the shipped cross-reference without the records of the account of the first category balance
Run from the root of the repository: python3 references/cases/CBACT04C/account-without-xref/make_inputs.py"""
import os
here = os.path.dirname(os.path.abspath(__file__))
t = open('legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.TCATBALF.PS', 'rb').read()
x = open('legacy/app/data/EBCDIC/AWS.M2.CARDDEMO.CARDXREF.PS', 'rb').read()
acct = t[0:11]
out = b''.join(x[i:i + 50] for i in range(0, len(x), 50) if x[i + 25:i + 36] != acct)
assert 0 < len(out) < len(x)
open(os.path.join(here, 'XREFFILE'), 'wb').write(out)
print(f"{(len(x) - len(out)) // 50} cross-reference records removed for account {acct.decode('cp037')}")
