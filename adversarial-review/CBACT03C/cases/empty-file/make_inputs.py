"""Input of CBACT03C/empty-file: XREFFILE allocated but holding no record (0 bytes).
The source opens it INPUT (CBACT03C.cbl:120), the first READ answers end of file (status 10, :98-99), the loop ends.
Run from the root of the repository: python3 adversarial-review/CBACT03C/cases/empty-file/make_inputs.py"""
import os
here = os.path.dirname(os.path.abspath(__file__))
open(os.path.join(here, 'XREFFILE'), 'wb').write(b'')
