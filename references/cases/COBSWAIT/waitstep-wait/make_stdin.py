"""SYSIN of job WAITSTEP step WAIT, copied unchanged from the in-stream data of the job (the line after
`//SYSIN    DD *`, all 80 columns, legacy/app/jcl/WAITSTEP.jcl). Run from the root of the repository: python3 <this> ."""
import os, sys
here = os.path.dirname(os.path.abspath(__file__))
lines = open(os.path.join(sys.argv[1] if len(sys.argv) > 1 else '.', 'legacy/app/jcl/WAITSTEP.jcl'), encoding='latin-1').read().split('\n')
i = next(n for n, l in enumerate(lines) if l.startswith('//SYSIN'))
open(os.path.join(here, 'sysin.txt'), 'w', encoding='latin-1').write(lines[i + 1].rstrip('\r')[:80].ljust(80) + '\n')
