# Foundation: report

*Date. Inputs: `suggested-destination-stack.md` (approved: log row), `bounded-contexts/` (verify passed),
`decision-log.md` (rows read up to id). Decisions taken in this run: ids.*

## 1. What was taken and what was built

*Versions and images taken from the document, with any that had to change (log row). The modules, as a
table: module, kind (shared, context, application, tests), depends on. What runs in containers: services,
profiles, the one command that starts everything.*

## 2. Checks, core and interfaces

*Rules: a table with rule id, how it is checked, fixtures caught / fixtures written; the last line of
`prove_checks.py`. Core: what each part covers, how many reference vectors, what is labelled `not verified
by execution`. Interfaces: a table from each row of `interfaces.md` to its Java type.*

## 3. What is not there

*Rules not enforced yet and why. Parts of the document's topology not built. Core features left out
because nothing uses them. Defects found in the inputs or in the method's tools. What the next step needs
that this one could not give.*

## 4. Commands

*The clean-state run of step 8, command by command, with the last line of each. What was downloaded
(images, sizes) and the commands that remove it. How to rerun the module check and the proof of the checks.*
