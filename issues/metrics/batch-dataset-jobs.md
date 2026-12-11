# batch-dataset-jobs (#58)

Fifteen define/refresh jobs added to `destination/batch/.../jcl/Jobs.java`, and what the runner lacked for them:
IEBGENER (owed by JRR3), SDSF sending CEMT commands to the online region's operator API (S5), IDCAMS DEFINE
ALTERNATEINDEX / PATH / GENERATIONDATAGROUP and BLDINDEX (S11), GDG limits with roll-off, `DD DUMMY`. Test
`DatasetJobsIT`, 12 tests, expected values from the JCL and the sample files.

- First run of `DatasetJobsIT` green (12/12). Two mutation runs made it fail: 7/12, then 6/12.
- The acceptance command of the issue (full `tools/ci.sh` plus the report checks) ran once, on the clean commit
  `e032b7a`: `ci: OK`, exit 0; conformance 21 rules, 0 failed; gate 0 problems.
- No stop. No change outside `destination/batch/`: no compose, POM, lock or conformance change.
- Decisions DJ1-DJ10 are in the pull request, to be copied into `decision-log.md` by whoever merges.
- Owed elsewhere: nothing in the product puts the sequential sample datasets on the `datasets` volume.
- Lost time: the first compile and the first test launch did not run, because `timeout` does not exist on this
  macOS host (exit 127). Seen and run again without it.
