# Issues: report

*Date. Inputs: the outputs of the earlier steps (`tools/ci.sh`: `ci: OK`), `decision-log.md` (rows read up to
id). Repository. Decisions taken in this run: ids.*

## 1. What was produced

*Units by kind (programs, data access, added) and by stage and context, as a table. The last line of `plan`,
`manifest`, `render`, `publish`. The issues open for the pilot, with their numbers.*

## 2. What had to be decided

*Every unit added: what it covers, what shows it is done, log id. Exclusions by kind, with the reason and the
number of files. Dependencies added. What the council said, if one was held.*

## 3. What is not there

*Units whose "done" rests on tests that do not exist yet, and what test is missing. Programs whose tests are
readings, not recordings, and scenarios that cannot be run: what an agent can and cannot be held to. Where
two agents could still collide. Defects found in the inputs or in the method's tools.*

## 4. Commands

*How to regenerate plan, manifest and issues; how to open more issues (`publish --ready`); how to see the
state of the queue (`gh issue list --label ready`).*
