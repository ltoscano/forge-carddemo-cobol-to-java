# Card format

One JSON file per program, written by `scripts/build_cards.py`. Never edit a card by hand: change the facts
(extractor) or the notes, then rebuild. The `.md` file beside it is the same content for people.

| Field | Content |
| --- | --- |
| `program`, `path`, `module` | program name, source path relative to the legacy root, module it belongs to |
| `lines`, `code_lines` | physical lines; lines of code as counted by the extractor |
| `family` | from the independent census: `online` (has transaction-monitor commands), `batch` (run by a job step), `subprogram` (only reached by CALL), or one of the `...-not-run...` / `...-not-called...` values when nothing references it |
| `starts.transactions` | transaction codes that start it |
| `starts.jobs` | `{job, step, path, parm}` for each job step that runs it |
| `starts.called_by` | programs that CALL it |
| `starts.control_from` | `{program, kind}` for transfers of control into it (XCTL, LINK, START) |
| `inputs.linkage_parameters` | whether it receives parameters (PROCEDURE DIVISION USING) |
| `inputs.screens`, `outputs.screens` | `{map, mapset, evidence}` for maps received and sent |
| `inputs.data`, `outputs.data` | one entry per data store read (input) or written (output); a store that is read and updated appears in both |
| `inputs.sql`, `outputs.sql` | `{verb, table, evidence}`; reads are SELECT/DECLARE/OPEN/FETCH/CLOSE, writes are INSERT/UPDATE/DELETE/MERGE |
| `inputs.messages`, `outputs.messages` | `{api, evidence}` for queue gets and puts |
| `inputs.ims` | whether it uses the hierarchical database (segments are not extracted) |
| `outputs.jobs_submitted` | jobs it submits |
| `control` | `calls` (`{target, in_tree, evidence}`), `calls_dynamic`, `xctl`, `link`, `start`, `return_transid`, `other_cics_commands` (verb → count) |
| `copybooks` | `{name, path, evidence}`; `in_tree: false` when the member is not among the sources |
| `unresolved` | what the extraction could not settle, in words |
| `notes` | `null`, or `{source, text}` with the content of `notes/<PROGRAM>.md`: written by a model, not extracted |

A data entry:

| Field | Content |
| --- | --- |
| `store` | the name the program uses: DD name for batch files, file name for the transaction monitor |
| `dataset` | the dataset it resolves to, or `null` when not resolved |
| `access` | `batch` or `cics` |
| `operations` | verbs found (READ, WRITE, REWRITE, DELETE, STARTBR, READNEXT, READPREV, ENDBR) |
| `records` | record names moved in or out |
| `evidence` | list of evidence |
| `file`, `organization`, `open_modes` | batch only: the COBOL file name, its organization, the OPEN modes |
| `dataset_from_job_of_caller` | present when the program is a subprogram and the dataset was found in the job step of the program that calls it; the value is that caller |

Evidence is `{"at": "<path>:<line>", "expect": "<text>"}`. `check_cards.py` verifies that the line exists and
that the expected text is on it or within the following 14 lines (statements continue across lines). It also
rebuilds every card from the facts and requires the card on disk to be identical, so a card edited by hand fails.

## graph.json

`nodes`: `{id, type}` with ids prefixed `PGM:`, `TRN:`, `JOB:`, `DATA:`, `TABLE:`, `MAP:`, `QUEUE:`, `CPY:`.
`edges`: `{from, to, kind, evidence}` with kinds `STARTS`, `EXEC`, `CALL`, `XCTL`, `LINK`, `START`, `READ`,
`WRITE`, `SQL-<verb>`, `RECEIVE`, `SEND`, queue API names, `SUBMIT`, `COPY`. A program that is called but is
not among the sources is a node of type `external-program`.
