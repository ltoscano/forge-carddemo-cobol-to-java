# Schema `deps.json` (output of `legacyscan scan`)

All paths are relative to the root of the analysed repo; line numbers are physical (1-based) in the source file.

| Key | Type | Content |
|---|---|---|
| `config_name`, `commit` | str | name from the config; `git rev-parse HEAD` of the repo, only when the analysed folder is the root of a git work tree (empty otherwise, never the enclosing repository's commit) |
| `scope_modules` | [str] | ids of the modules with `in_scope: true` |
| `programs` | {NAME: obj} | one object per COBOL program (see below) |
| `copybooks` | {NAME: {path, records:[str], fields:[field]}} | `field` = `{level,name,pic,usage,redefines,occurs,value,line}` |
| `copybook_users` | {COPYBOOK: [program]} | who includes the copybook (`COPY name`, `COPY 'name'`, `EXEC SQL INCLUDE name`) |
| `record_to_copybook` | {RECORD-01: COPYBOOK} | level 01 -> copybook that defines it |
| `xctl`, `link`, `start`, `return_transid` | {program: [target]} | CICS control transfers; unresolved targets start with `?` |
| `cics_file_rw`, `cics_file_rw_lines` | {FILE: {program: [verb]}} / line numbers | EXEC CICS file accesses |
| `bms_maps` | {map: path} | screen maps |
| `csd_files`, `csd_transactions`, `csd_programs`, `csd_tdqueues` | | transaction-monitor resource definitions; `csd_transactions[TRANS] = {program, description, module}` |
| `jcl` | {JOB: {job,module,path,steps:[{step,pgm,exec_pgm,runs_via,proc,parm,cond,dds:[{dd,dsn,disp,inline}]}],idcams_defs:[{kind,name,keys,recordsize,relate}]}} | procs are keyed with the suffix `jcl.proc_suffix`. `pgm` = the program the step runs; `exec_pgm` = the literal `EXEC PGM=`; they differ when a launcher starts the program (`runs_via`: IMS `DFSRRC00` PARM, or one DSN `RUN PROGRAM` in an in-stream `SYSTSIN`). `parm` is the whole PARM value. `inline` = lines of in-stream data (`DD *` / `DD DATA`) |
| `scheduler_jobs` | {'FOLDER/JOB': {job, member, folder, in:[cond], out:[cond], out_deleted:[cond], days, max_rerun}} | one entry per job instance (a job scheduled in two folders is two entries); entry conditions, conditions added and deleted on completion |
| `inventory` | {module:type: [file]} | counts per type |

## `programs[NOME]`
`path, module, program_id, loc, is_cics, copies[] (COPY members and EXEC SQL INCLUDE members), copies_line{}, calls[] (CALL 'literal' or CALL "literal"), calls_line{}, calls_dynamic[] (CALL identifier, quoted literals excluded), selects[{file,ddname,org,access,record_key,alt_key,line}],
fd_records, file_recs, file_io{file:{VERB|open:MODE: line}}, cics[{verb,line,...}], sql[], sql_stmts[], dli[], mq[] (MQ API names called),
mq_facts{api_calls,options,queue_literals,syncpoint,trigger_retrieve,wait_interval}, layouts{01: [field]} (only 01 levels matching `cobol.layout_regex`), submits_proc[], submits_line{}`.
