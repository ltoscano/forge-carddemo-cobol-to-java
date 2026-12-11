# prog-COPAUS2C (#49): stopped

COPAUS2C (244 lines, online, LINKed with a 272-byte commarea) is translated to
`destination/authorizations/src/main/java/org/carddemo/authorizations/online/COPAUS2C.java` and registered by
`META-INF/carddemo/programs/COPAUS2C`. `destination/translated/COPAUS2C` is not added, and no pull request is
opened.

The quick run gave 0 passed, 3 cannot be set up, 7 failed. All 7 failures come from commarea fields the scenarios do
not give. Their author stated in prose what those fields hold (`tests/scenarios/COPAUS2C/codex-answer.md:3`: spaces
and zeros), but no `given-defaults.json` carries that convention. `scenarios.py defaults` would not apply it anyway,
because it fills only `given.commarea` and these scenarios put their input in `when.link.commarea`.

Experiment, not committed: with the stated defaults written into `when.link.commarea` (221 values), the unchanged
translation passed 7 of 7 runnable scenarios.

What is owed is a `method` pull request, as in LR1 / M66 / AVR1. The facts are in the comment on #49. Label:
`needs-attention`.
