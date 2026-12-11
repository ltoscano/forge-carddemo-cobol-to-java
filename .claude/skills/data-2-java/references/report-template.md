# Data: report

*Date. Inputs: `bounded-contexts/` (verify passed), `program-cards/`, `destination/` (foundation report of
date), `decision-log.md` (rows read up to id). Decisions taken in this run: ids.*

## 1. What was produced

*One table: layouts (records, fields, how many compared with the compiler and how many differ), stores
(files, with layout, with sample, open), screens (maps, fields, input fields), tables (tables, columns,
keyed files not generated). The last line printed by each script.*

## 2. What had to be decided

*Every open point the scripts listed, as a table: store, what was open, what was decided, log id. What the
data check found in the samples (irregular records, fields that are not text) and what was done about it.*

## 3. Round trip, and what is not there

*A table: file, records, loaded rows, unload identical (yes/no). The planted defects and the check that
caught each. Then what is missing: files without sample data, files without a table and why, tables not
generated, flags of the layouts that were left alone, defects found in the inputs or in the method's tools,
what the next step needs that this one could not give.*

## 4. Commands

*The clean-state run, command by command, with the last line of each. What was built or downloaded and how
to remove it. The three verify commands.*
