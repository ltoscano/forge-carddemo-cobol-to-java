# FILE STATUS probe

What the reference runtime (GnuCOBOL 3.2, image `carddemo-cobol-reference:local`, the compiler options of the
reference runs, decision F10) answers to the file statements no program of the legacy exercises: statements on a
file that is not open or open in another mode, REWRITE and DELETE without a READ, READ after the end, START,
dynamic access. The classes of `org.carddemo.sharedcore.batch` take these values, except where they say that z/OS
documentation differs. Run from this folder (writes `probe`, `ks`, `kr`, `kd`, `ps` next to the source; delete them
after):

```bash
docker run --rm --network none -v "$PWD":/work -w /work --entrypoint sh carddemo-cobol-reference:local -c \
  'cobc -x -std=ibm -fbinary-truncate -fsign=EBCDIC -fdefault-colseq=EBCDIC -o probe PROBE.cbl &&
   DD_KSFILE=/work/ks DD_KRFILE=/work/kr DD_KDFILE=/work/kd DD_PSFILE=/work/ps DD_MSFILE=/work/ms-missing ./probe'
```

`output.txt` is the output of that run on 2026-11-30 (the line "program compiled against libxml" that the image
writes to standard error is left out).
