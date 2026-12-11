# Template of `program-cards/REPORT.md`

Four sections, in this order. Replace the guidance in italics. Keep it short: the cards are the product, the
report only says how far they can be trusted.

```markdown
# Program cards: report

*Date. Legacy analysed. Previous artifact read: `suggested-destination-stack.md` (date).*

## 1. What was done

*Scope and extractor taken from the previous step. Totals: programs in the census, cards built, graph nodes
and edges, references to the sources verified. Final line of `check_cards.py` and of `mutation_test.py`.
Anything in the previous document that the sources contradict.*

## 2. Differences found and how each was closed

| Cause | Programs affected | Which side was wrong | How closed |
| --- | ---: | --- | --- |

*"How closed" is one of: extractor fixed (file changed, test added, tool's tests pass) / accepted, with the
reason and the source line that proves it / left for later. A defect of the method's own tools (`tools/`, a
skill's script) is listed here as such: it is not fixed in the run.*

## 3. What remains

*Unresolved items still on the cards, by kind, with a count. What this step could not extract and what it
would take. Facts the next step should know: data stores written by several programs or by both online and
batch programs, stores that appear under two names, programs that nothing starts. Facts, not proposals.
How many notes a model wrote.*

## 4. Commands

*Pointer to `evidence/commands.md`, which lists every command that produced a number in this report.*
```
