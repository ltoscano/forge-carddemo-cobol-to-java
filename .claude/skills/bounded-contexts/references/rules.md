# Grouping rules

Applied by `scripts/partition.py`, in this order, on the program cards. Every program and every data entity
in the output carries the rule that placed it. The principle is single ownership of data: an entity belongs
to one context; a program of another context that uses it does so through an interface.

A **data entity** is a data store or a table as named on the cards (the dataset when it was resolved,
otherwise the name the program uses), after the aliases in the decisions file. A hierarchical database whose
segments were not extracted counts as one entity written by every program that uses it; its context is
marked provisional.

## Entities

| Rule | Statement |
| --- | --- |
| E1 | An entity written by exactly one program and read by no other program is a **private output** of that program (a report, an extract, a reject file). It does not found a context; it follows its writer. |
| E2 | An entity whose writer programs are a subset of the writers of another entity joins that entity's group (the closest one by overlap of writers, then by name). |
| E3 | Every other written entity is the **anchor** of a context. |
| E4 | An entity that no program writes (reference data, input files) is owned by the context with most reader programs; ties by name. |
| E5 | An entity read only by programs that no rule placed stays with them. |

## Programs

| Rule | Statement |
| --- | --- |
| P1 | A program that writes anchored entities goes to the context where it writes most (number of write statements); a tie is broken by where it reads most, then by name. Its writes elsewhere become interfaces. |
| P2 | A program that only reads anchored entities goes to the context it reads most; ties by name. |
| P3 | A program that reads only entities nobody writes goes with the entity it reads most. |
| P4 | A program that touches no shared data follows the programs that call it, or failing that the programs it calls, when they are all in one context. |
| P5 | What is left (menus, utilities, programs nothing starts) forms the group `no-shared-data`. |

## Interfaces and order

- Every access by a program to an entity owned by another context is an **interface**: consumer, provider,
  entity, read or write, programs, evidence. Writes are the ones that constrain parallel work.
- Transfers of control between contexts (XCTL, LINK, CALL) are counted separately: they are navigation, not
  data ownership.
- **Order**: a context comes after the contexts whose data it uses. Contexts that use each other's data form
  one unit. Units in the same stage can be built in parallel.

## What the rules do not do

They do not look at names, business meaning or size, and they are not tuned by parameters. When the result
looks wrong for a reason the rules cannot see, the remedy is a decision by a person, written with its reason
in `bounded-contexts/decisions.json`:

- `aliases`: two names on the cards are the same data (an alternate-index path and its base file, a DD name
  that was not resolved). Needs evidence from the legacy definitions. With `"program": "<NAME>"` the alias
  holds for that program only: for a program that no job runs, whose DD names nothing binds, and where the
  same DD name means another dataset elsewhere. Such a binding is an assumption: say so in the reason.
- `moves`: a program belongs to another context.
- `owners`: the context that owns an entity no program writes. For such data the rule is a vote among
  readers, which a single move can overturn; a person may fix the owner. Not allowed for data that a
  program writes: there ownership follows the writers.
- `names`: a readable id for a context instead of the generated one.

Moves and owners are applied before the rules, so everything else is placed around them: a moved program
takes along its private outputs and the programs that follow it. The script applies the decisions and lists
them in its output; it never invents one.
