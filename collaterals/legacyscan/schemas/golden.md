# Golden fixture schema
Directory `golden/<program>/`: `expected.stdout` (output of the legacy program), `case.json` (`program, exit_code, stdout_lines, record_layout{copybook,record,header_lines,footer_lines}, mask[]`),
`manifest.json` (`tool, cobc, program, source{path:sha256}, copybooks_candidates{path:sha256}, inputs{DD:{source,sha256,loader}}, outputs{file:sha256}, commands[], env, program_exit_code`), `loader_<DD>.cbl`.
`golden/work/` = binaries and indexed files, regenerable, NOT to be versioned.
`characterize-report.json`: `{golden, actual, record_length, masked[], differences[{kind: field|record-count|header|footer, record, field, expected, actual}], equal}`.
