#!/usr/bin/env bash
# The whole application from a clean checkout (issue #64, unit end-to-end): build and start the product, run a
# cycle of the batch on the samples, walk one path of the online and submit a report, compare every output that
# has a recording in references/cases/, stop everything. Host: Docker, Git, Python 3. Exit 0 only if every
# comparison holds. Usage: destination/end-to-end/run.sh   (the port 8080 of the host must be free: the ui).
# What is compared and why: e2e.py; the decisions E2E1-E2E8 in the pull request of #64.
set -uo pipefail
exec python3 -I "$(cd "$(dirname "$0")" && pwd)/e2e.py" "$@"
