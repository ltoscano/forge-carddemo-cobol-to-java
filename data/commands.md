# Data step: commands that build, pull or install

Nothing was downloaded or installed by this step. Every image it used was already in the Docker image store,
built or pulled by the foundation step (`foundation/evidence/commands.md`):

| Command | What it uses | Why |
|---|---|---|
| `python3 .claude/skills/data-2-java/scripts/layouts.py ... --compare-with-compiler carddemo-cobol-reference:local` | image `carddemo-cobol-reference:local` (GnuCOBOL 3.2, built by the foundation), `docker run --rm --network none` | second count of the copybook record lengths |
| `docker compose --profile tools run --rm -T build-tools sh -c 'javap ...'` (in `destination/`) | image `carddemo-build-tools:local`, volume `carddemo_m2` | read the Jackson 3 API already on the loader's classpath |
| `docker compose --profile test run --rm -T test` (in `destination/`) | images `carddemo-build-tools:local`, PostgreSQL 18.7 and Artemis 2.57.0 (pinned in `destination/lock/images.txt`) | build and tests, including `RoundTripIT` |
| `data/evidence/clean-run.sh` | `docker compose build --no-cache`, `up -d --wait`, the test service, `./conformance/check.sh` | the clean-state run of section 4 of the report |

`docker compose build --no-cache` rebuilds the project images `carddemo-*:local`; Maven artifacts come from the
BuildKit cache and the volume `carddemo_m2`, already filled by the foundation (the dependency lock did not change).

Remove what this step added: nothing outside `experiment-03/`. The containers and volumes of the project are
removed with `cd destination && docker compose --profile '*' down -v`; the images as in `foundation/REPORT.md`
section 4.
