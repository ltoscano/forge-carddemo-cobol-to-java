#!/usr/bin/env bash
# Produce the reference vectors of the shared core by running COBOL: compile VECTORS.cbl with GnuCOBOL 3.2 in the
# reference image (service cobol-reference of compose.yaml), run it, and copy its two outputs into the test
# resources of shared-core. Host needs Docker only.
#
# Compiler options, and why (read from `cobc --help` and /usr/share/gnucobol/config/*.conf in the image):
#   -std=ibm             IBM dialect: binary sizes 2-4-8 bytes, big-endian, hostsign (F accepted as a sign of
#                        signed packed data, as NUMPROC(NOPFD)), move-ibm. It also sets arithmetic-osvs (intermediate
#                        precision limited to the receiving field), recorded in the report.
#   -fbinary-truncate    truncate binary fields to the digits of their picture: TRUNC(STD) of the provisional
#                        profile (decision S12); ibm-strict.conf sets binary-truncate: no
#   -fsign=EBCDIC        signed DISPLAY fields carry the EBCDIC overpunch ({, A-I positive, }, J-R negative), so
#                        that the bytes of a zoned field, translated with cp037, are the bytes of the mainframe field
#   -fdefault-colseq=EBCDIC   alphanumeric comparisons in EBCDIC order (decision S3), for collation.txt
#   -free                free-form source
set -euo pipefail
cd "$(dirname "$0")/../.."
OPTS="-x -free -std=ibm -fbinary-truncate -fsign=EBCDIC -fdefault-colseq=EBCDIC"
DEST=shared-core/src/test/resources/vectors
mkdir -p "$DEST"
docker compose --profile tools run --rm -T --entrypoint sh cobol-reference -c "
  set -e; mkdir -p /tmp/v; cd /tmp/v
  cobc $OPTS -o vectors /work/VECTORS.cbl 1>&2
  ./vectors 1>&2
  cobc --version | head -1 > cobc-version.txt
  tar -cf - vectors.dat collation.txt cobc-version.txt" | tar -C "$DEST" -xf -
cp tools/cobol-reference/collation-keys.txt "$DEST/"
echo "cobc options: $OPTS" > "$DEST/cobc-options.txt"
( cd "$DEST" && shasum -a 256 vectors.dat collation.txt collation-keys.txt )
