# Demo script (10 minutes)

This script runs live in the lab. Every step is reproducible from a clean clone.
All commands are executed from the repository root. Set a temporary data file so the
demo does not touch any personal data:

```bash
export READING_LIST_DATA="$PWD/demo-books.json"     # Git Bash / macOS / Linux
# set READING_LIST_DATA=%CD%\demo-books.json        # Windows CMD
```

`demo-books.json` is gitignored (the `data/` and `*.json.bak` patterns cover runtime
data; if needed, delete the file after the demo).

## Part 1 — build, test, analysis (3 min)

Show that the whole toolchain runs from one command:

```bash
./gradlew clean build
```

Points to make while it runs:

1. The wrapper (8.10.2) is committed — no local Gradle install is required.
2. `detekt` runs before compilation and must report **zero findings**.
3. `test` runs **68 JUnit 5 tests**.
4. `jacocoTestCoverageVerification` enforces an 85% line floor; current line coverage
   is **94.4%**. If any gate fails, `build` fails.

Open the reports if time permits:

```bash
# build/reports/jacoco/test/html/index.html
# build/reports/detekt/detekt.html
```

## Part 2 — feature walkthrough (5 min)

Run each command and let the output speak for itself.

```bash
# 1. Add three books with tags
./gradlew -q run --args="add 'Clean Code' --author Martin --isbn 9780132350884 --tags oop,quality"
./gradlew -q run --args="add 'Functional Programming in Scala' --author Chiusano --tags fp,scala"
./gradlew -q run --args="add 'The Pragmatic Programmer' --author Hunt --tags oop,career"

# 2. List all, then filter by tag (inverted index, O(1) lookup)
./gradlew -q run --args="list"
./gradlew -q run --args="list --tag oop"

# 3. Lifecycle: start then finish with a rating
#    copy an id from the list output
./gradlew -q run --args="start <id>"
./gradlew -q run --args="finish <id> --rating 5"

# 4. Rate a finished book; try rating an unread book to show the guard
./gradlew -q run --args="rate <id> --rating 4"
./gradlew -q run --args="rate <other-id> --rating 5"   # prints: error: only read books can be rated

# 5. Tag maintenance
./gradlew -q run --args="tag <id> --add favourite --remove oop"

# 6. Search across title, author and tags
./gradlew -q run --args="search scala"

# 7. Statistics (status counts, average rating, tag counts)
./gradlew -q run --args="stats"

# 8. Persistence across JVM invocations: data file survives; remove a book
cat "$READING_LIST_DATA"
./gradlew -q run --args="remove <id>"
./gradlew -q run --args="stats"
```

Narration anchors:

- Each `run` is a **separate JVM**. The data file is reloaded at startup — that is
  the persistence proof.
- Every mutation is saved atomically (temp file + `ATOMIC_MOVE`).
- Illegal input is reported as one `error:` line with a non-zero exit code, no stack
  trace.

## Part 3 — invalid input and exit code (1 min)

```bash
./gradlew -q run --args="frobnicate"
./gradlew -q run --args="add 'No Author'"
./gradlew -q run --args="rate <id> --rating 9"
```

Each prints a single human-readable error. Explain that parsing is total: invalid
input never reaches the domain, and domain errors are converted uniformly by `Main`.

## Part 4 — close (1 min)

Recap the mapping to grading criteria:

| Criterion | Evidence |
|---|---|
| Working software (30%) | Ten CLI commands, lifecycle guards, JSON persistence |
| Toolchain (30%) | Committed wrapper, pinned deps, clean-clone build, feature-branch stage history |
| Tests & analysis (20%) | 68 tests, 94.4% line coverage, detekt 0 findings, gates in `check` |
| Documentation (10%) | README, REPORT.md, PROJECT_RECORD.md |
| Presentation (10%) | This live demo |

## Anticipated questions

**Why a hand-written parser instead of a CLI library?**
The grammar is small (ten commands, one-value flags). A hand-written parser is
fully testable, has no dependency, and lets validation errors be raised uniformly as
`ValidationError`. A library would add a version to pin and a API to learn for no
functional gain at this scale.

**Why are two data structures needed?**
They solve real query costs: `list --tag` would otherwise scan every book (now an
O(1) index lookup), and `--sort rating` would re-sort on every call (now a
pre-ordered `TreeSet`). Tests assert their exact behaviour, and `PROJECT_RECORD.md`
records the reasoning.

**Why immutable `Book`?**
The rating-sorted `TreeSet` must not have its comparison keys mutated while an
element is stored. Returning a new `Book` from `start`/`finish`/`rate`/`withTags`
makes that impossible by construction.

**Why a DTO instead of annotating `Book` for serialization?**
The domain then has zero framework dependencies and can be tested without I/O.
The wire format (ISO-8601 timestamps, enum-name status) is an explicit boundary that
can evolve independently of the domain.

**How is a clean-clone build guaranteed?**
The wrapper and all dependency versions are committed. The JVM toolchain is pinned
to 17, and the foojay resolver provisions a matching JDK if the host lacks one.
`./gradlew clean build` was verified in a fresh clone.

**What happens if two writes race or the process crashes mid-write?**
Writes go to a sibling temp file then `ATOMIC_MOVE` into place; a crash cannot leave
a half-written data file. Concurrent multi-process writes are out of scope for this
single-user CLI.

**Were static-analysis suppressions used?**
No. Every detekt finding was resolved by refactoring. `detekt.yml` sets
`maxIssues: 0`.

**Why feature branches?**
The assignment requires the commit history to read as a work narrative. A branch is
created when a stage starts (not retroactively) and kept at the commit that closes
it; the commit message states the change and the verification, and a stage reaches
`main` only after `./gradlew clean build` passes.
