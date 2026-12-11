#!/usr/bin/env bash
# The GitHub configuration the method needs, on a new repository:  tools/github_setup.sh OWNER/NAME
# Only labels: the workflow comes with the files (.github/workflows/checks.yml), and no secret, webhook or branch
# protection is used. The labels of the contexts and of the stages are created by step 7 when it publishes the
# issues (.claude/skills/issues-2-java/scripts/issues.py), from the contexts of the legacy at hand.
set -euo pipefail
repo="${1:?usage: tools/github_setup.sh OWNER/NAME}"
label() { gh label create "$1" --repo "$repo" --color "$2" --description "$3" --force; }
label ready           0e8a16 "may be taken by an agent"
label blocked         b60205 "waits for the issues it depends on"
label in-progress     fbca04 "taken"
label in-review       1d76db "pull request open"
label needs-attention d93f0b "the source contradicts the tests, or the agent stopped"
label method          5319e7 "a change of the method itself: may touch protected paths"
label finding         b60205 "Found by the adversarial review: test hole, translation defect or reference doubt"
