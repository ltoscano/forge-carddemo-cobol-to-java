# Parity tests: report

*Date. Inputs: `references/` (coverage exit 0, n cases), `data/` (verify passed), `destination/`,
`decision-log.md` (rows read up to id). The other model: tool, model, sandbox. Decisions taken in this run: ids.*

## 1. What was produced

*One table: program, family, kind of test (recordings / reading), cases or scenarios, paragraphs reached
(readings only). Totals. The last line of `prompts`, `ask`, `check` and `coverage`. The two contracts in a
few lines each, with the file that holds them.*

## 2. What had to be decided

*The contracts and how an implementation is found (log ids). How outputs kept as the runtime wrote them are
compared. What the harness does with keys the scenario format does not name. Programs asked twice and why.
Reasons that hold for all programs.*

## 3. How far the tests can be trusted, and what is not there

*The sample read by this session: how many scenarios, how many agreed, the disputed ones with both readings.
Programs or scenarios unusable after the second answer. Paragraphs explained rather than tested, by reason.
What a recording cannot show (from the references report) and what a reading cannot. The proofs of the
harnesses and of the check: stand-in, what was changed, the failure. Defects found in the inputs or in the
method's tools.*

## 4. Commands

*The clean-state run, command by command, with the last line of each and the counts: tests green of the
earlier steps, tests red with `not translated yet`, tests red for any other reason (0). How to run the
tests of one program. The other model's tokens and time. What was built or downloaded and how to remove it.*
