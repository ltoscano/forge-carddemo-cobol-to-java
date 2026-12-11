# batch-external-edges (#45): resumed after EER2, pull request opened

The earlier run stopped (EER1): it needed a pinned FTP image and the versions of Commons Net and PDFBox. PR #185
(EER2) put them on `main`, and the issue said "May go on". This run merged `origin/main` into the branch, checked
that #44 is closed and that `main` is green on `bb3dda7`, and did the rest.

Written, all under `destination/batch/` plus the regenerated `destination/lock/maven-dependencies.txt`:
- jobs FTPJCLS and TXT2PDF1 in `Jobs`;
- the utilities FTP (Commons Net) and IKJEFT1B with `%TXT2PDF` (PDFBox);
- the FTP endpoint taken from configuration;
- `ExternalEdgesIT`, 6 tests. The FTP server runs as a container on the test container's own network, so no host
  ports are published.

What happened on the way:
- One compilation error.
- The architecture rule `floating-point-amounts` refused the float parameters of PDFBox's drawing API. The page
  content is now written as PDF operators with integer operands.
- Three mutations turned 4 of the 6 tests red, as intended.
- Acceptance command (full `tools/ci.sh`): exit 0, `ci: OK`, 21 conformance rules, 0 failed.

Decisions EE1 to EE8 are in the pull request. Layout parity of the PDF is unresolved (S15).
