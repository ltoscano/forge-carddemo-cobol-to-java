# Facts schema read by the builder

`build_cards.py` reads one JSON file (`deps.json`) in the schema produced by `legacyscan scan`; the full
description is in `collaterals/legacyscan/schemas/deps.md`. These are the keys the builder and the check
actually use. An adapter for another extractor has to provide them; a key it cannot provide is given empty,
and what is missing then shows up as unresolved items or reconciliation differences rather than silently.

Top level:

| Key | Shape | Used for |
| --- | --- | --- |
| `programs` | `{NAME: program}` | everything |
| `csd_transactions` | `{TRANSACTION: {program}}` | how a program starts; count reconciled with a plain text count |
| `csd_files` | `{FILE: dataset}` | dataset of a transaction-monitor file |
| `xctl`, `link`, `start`, `return_transid` | `{PROGRAM: [target]}` | transfers of control; an unresolved target starts with `?` |
| `jcl` | `{JOB: {path, steps: [{step, pgm, parm, dds: [{dd, dsn}]}]}}` | job steps that run a program; DD name to dataset |
| `copybooks` | `{NAME: {path}}` | whether a copybook is among the sources |

`programs[NAME]`:

| Key | Shape |
| --- | --- |
| `path`, `module`, `loc` | source path, module id, lines of code |
| `calls`, `calls_line`, `calls_dynamic` | static CALL targets, their lines, identifiers used in dynamic CALLs |
| `copies`, `copies_line` | COPY members and their lines |
| `cics` | `[{verb, line, file, file_resolved, into, from, map, mapset}]` |
| `selects` | `[{file, ddname, org}]` |
| `file_io` | `{FILE: {VERB: line, "open:MODE": line}}` |
| `file_recs` | `{FILE: {VERB: [record]}}` |
| `sql_stmts` | `[{verb, table, line}]` |
| `mq_facts` | `{api_calls: [{name, line}]}` or null |
| `dli` | true when the program uses the hierarchical database |
| `submits_proc`, `submits_line` | jobs submitted and their lines |
