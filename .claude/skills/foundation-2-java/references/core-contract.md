# The shared core: what it must contain

The shared module is the only code every context depends on. It answers, once, the questions that would
otherwise be answered differently by each agent. It knows nothing of the application: no record, no table,
no program name. Keep each part to what the legacy actually uses (check the copybooks and the cards), and
say in the report what was left out because nothing uses it.

Where `decision-log.md` has decided one of the points below, the decision prevails over this page; where
it has not and the point matters, it is a decision of this run.

## 1. Field codec

From a field definition (picture, usage, sign, scale, length) to a Java value and back to bytes.

- Types: alphanumeric → `String`; every numeric with decimals or used as an amount → `BigDecimal` with the
  scale of the picture; integers → `long`/`int`/`BigDecimal` by size. Never `float` or `double`.
- Storage formats the legacy uses: zoned decimal (sign in the last byte, leading or trailing separate if
  present), packed decimal, binary of each size, alphanumeric in the code page of the data.
- Text is decoded with the code page decided for the data, and encoded back to the same bytes: a round
  trip of any valid record is byte-identical.
- **Storing a value follows COBOL, not Java**: truncation of high-order digits when the value does not fit,
  truncation (or rounding only where the statement says `ROUNDED`) of low-order decimals, padding and
  justification of alphanumerics, sign handling of unsigned fields. Each rule is one named operation, with
  the compiler-option profile as its only parameter.
- Invalid data (non-numeric bytes in a numeric field) is neither repaired nor rejected silently: the codec
  reports it, and the caller decides, because the legacy behaviour differs by statement.

## 2. Comparators

How two keys or two sort fields compare, **by field type**: character fields in the collating order
decided for parity, numeric fields numerically. One comparator per type, used by every key comparison,
browse and sort; a key declares the type of each of its parts. No comparison of keys anywhere else in the
project (a conformance rule can scan for `compareTo` on key types).

## 3. Record-file adapter

The interface through which a context reads and updates what was a keyed or sequential file, with the
semantics programs rely on, so that each program is translated against the same operations:

- read by key (exact, or equal-or-greater), browse forward and backward from a position, read for update
  followed by rewrite or delete, write with duplicate detection, each returning an outcome that maps one to
  one to the conditions the programs test (found, not found, duplicate, end of file, not open, ...);
- alternate keys, with the order of duplicates the log decided;
- the state "closed to online access" per file, if the log decided to keep it;
- sequential files and generations, as the batch programs use them.

Here it is an interface, its outcome types and a test double that honours the semantics in memory **for
unit tests of the core only**; the implementation on the real database is written with the first context
that needs it and is tested against the real database, never against the double.

## 4. Unit of work

One place that says where a unit of work begins and ends for an online interaction and for a batch step,
and what a rollback undoes, as the log decided (including any recorded deviation from the legacy). Programs
do not open or commit transactions themselves.

## 5. Compiler-option profile

The options of the original build that change results (truncation of binary fields, arithmetic precision,
sign processing) as one immutable configuration read by the codec. Tests whose expected value depends on
the profile say so in their name.

## Evidence for the tests

| Kind of expectation | Source |
| --- | --- |
| bytes of a stored value, result of a move, of an arithmetic statement, of a comparison | reference vectors produced by running COBOL in the reference container |
| behaviour the reference compiler does not share with the original platform (code page of the data, collating order, options it lacks) | vendor documentation, cited, test labelled `not verified by execution` |
| file-adapter semantics | the conditions the legacy programs test, cited by `path:line` from the cards |

A reference vector and a codec written from the same reading of the manual are not independent evidence:
the vectors must come from the execution, and the test must fail when one byte of a vector is changed
(try it once and say so in the report).
