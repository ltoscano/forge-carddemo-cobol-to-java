# Collaterals

Reusable helpers from earlier work, to be reused or judged, not trusted. One tool for now.

| Folder | What it is | Entry point | Needs | Known limits |
| --- | --- | --- | --- | --- |
| `legacyscan/` | Static analyser for COBOL/CICS/JCL/VSAM/MQ repositories: dependencies (COPY, CALL, SELECT/ASSIGN, EXEC CICS, EXEC SQL, MQ calls, JCL steps, CSD definitions, scheduler entries), read/write matrix, call graph, a bounded-context partition, a scan for sources of non-determinism, test groups | from `legacyscan/`: `python3 -m legacyscan all --repo <legacy> --config configs/<name>.yaml --out <dir>` | Python 3.10+, PyYAML, ripgrep; GnuCOBOL only for the `golden` command | Regex-based, not a parser. The code holds no application names: conventions (directories, dataset prefix, entry program) live in `configs/*.yaml`. `configs/example-generic.yaml` is a commented template; `configs/carddemo.yaml` was written for one application. Not run in this folder yet. |

Nothing else is provided: any other analysis capability is to be found among existing open-source tools or
built.
