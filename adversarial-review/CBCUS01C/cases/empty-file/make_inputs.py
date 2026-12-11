"""Inputs of CBCUS01C/empty-file: a customer master with no record at all (0 bytes).
OPEN INPUT succeeds on the empty file, the first READ ends with status 10 (CBCUS01C.cbl:93-105).
Run from the root of the clone: python3 <this folder>/make_inputs.py"""
import os
here = os.path.dirname(os.path.abspath(__file__))
open(os.path.join(here, 'CUSTFILE'), 'wb').write(b'')
