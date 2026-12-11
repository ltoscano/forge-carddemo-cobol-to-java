"""Constructed SYSIN for COBSWAIT, case zero-delay (adversarial review): A delay of zero: MVSWAIT is still called (COBSWAIT.cbl:37-38 have no condition).
Built like COBSWAIT/waitstep-wait: each card is the 8-character PARM-VALUE (COBSWAIT.cbl:31) in columns 1-8,
padded with spaces to 80 columns; nothing else is changed. Writes sysin.txt next to this script."""
import os
here = os.path.dirname(os.path.abspath(__file__))
CARDS = ['00000000']
open(os.path.join(here, 'sysin.txt'), 'w', encoding='latin-1').write(''.join(c.ljust(80) + '\n' for c in CARDS))
