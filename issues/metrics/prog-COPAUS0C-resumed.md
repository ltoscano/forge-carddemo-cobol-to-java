# prog-COPAUS0C (issue #56): resumed, pull request opened

Resumed after "May go on" on #56: the record defaults of CUSTDAT and ACCTDAT (PS0R1, #178) and the hex values of a
commarea (PS1R1 part 1, #180) are on main. The Java of the first run (`a0e4139`) is unchanged; this run merged
`origin/main`, ran `tools/ci.sh --quick authorizations COPAUS0C` (41 tests, 34 passed, 7 cannot be set up, 0 failed;
QUICK OK) and `tools/protected_paths.py --base origin/main` (5 files, 0 protected), then opened the pull request.
Decisions D1-D5 are in the pull request. Main's last run (1afcc0a) was waited for and was green.
