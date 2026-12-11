# data-cards (issue #1): note of the work

Unit `data-cards`, context `cards`: data access of AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS and
AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS on the tables of the loader, and the interfaces of `org.carddemo.cards.api`.

- Written: `destination/cards/src/main/java/org/carddemo/cards/data/` (KeyedTable, TableBrowse, TableLayout,
  EbcdicOrder, CardFiles, CardsOffered), static factories in `api/Cards` and `api/CardCrossReferences`, the POM of
  the module (spring-jdbc; test dependencies), `destination/lock/maven-dependencies.txt` rewritten by
  `./conformance/check.sh --write-lock`.
- Proof: 23 integration tests against PostgreSQL 18.7 (`CardDataFileIT`, `OfferedInterfacesIT`), all green; with one
  expected value changed in each, 23 of 23 failed (mutation run, then restored).
- Not done by this unit: the reset of the alternate-index order by the jobs that rebuild it (S11, BLDINDEX); an
  index for the EBCDIC order expression.
- Environment: the first baseline run of `tools/ci.sh` was invalid (files were edited in the same working copy while
  it ran, and its online test hung because the Docker disk was 97% full, Artemis blocking its addresses). With the
  user's approval, the Docker build cache and dangling images were pruned (`docker builder prune -f`,
  `docker image prune -f`; disk 97% to 88%) and the acceptance run was repeated on the committed branch.
- Decisions: in the pull request (K1 to K11); the time lost on the environment is part of the duration.
