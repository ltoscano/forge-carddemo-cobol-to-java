"""Constructed SYSIN for COBSWAIT, case trailing-spaces (adversarial review): The delay written left-justified with trailing spaces, not as eight digits: a value the program does not expect.
Built like COBSWAIT/waitstep-wait: each card is the 8-character PARM-VALUE (COBSWAIT.cbl:31) in columns 1-8,
padded with spaces to 80 columns; nothing else is changed. Writes sysin.txt next to this script."""
import os
here = os.path.dirname(os.path.abspath(__file__))
CARDS = ['3600    ']
open(os.path.join(here, 'sysin.txt'), 'w', encoding='latin-1').write(''.join(c.ljust(80) + '\n' for c in CARDS))
