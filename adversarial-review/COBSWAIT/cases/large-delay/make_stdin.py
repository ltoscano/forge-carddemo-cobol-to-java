"""Constructed SYSIN for COBSWAIT, case large-delay (adversarial review): A delay of 123456 centiseconds: more than four digits, the recorded case has 3600 (high-order digits are all zero).
Built like COBSWAIT/waitstep-wait: each card is the 8-character PARM-VALUE (COBSWAIT.cbl:31) in columns 1-8,
padded with spaces to 80 columns; nothing else is changed. Writes sysin.txt next to this script."""
import os
here = os.path.dirname(os.path.abspath(__file__))
CARDS = ['00123456']
open(os.path.join(here, 'sysin.txt'), 'w', encoding='latin-1').write(''.join(c.ljust(80) + '\n' for c in CARDS))
