# Assignment 1 — Individual Report

**Module:** Software Development Tools (NUIST–SETU Joint Programme)
**Assignment:** Kotlin CLI reading-list manager delivered through a professional toolchain
**Repository:** https://github.com/LuoYunze06/reading-list-manager
**Submitted:** Week 6

---

## 1. Requirement coverage

| CA requirement | Implementation | Evidence |
|---|---|---|
| Repository with written branching model, four feature branches at the real stage commits, narrative commit history | `BRANCHING_MODEL.md`; four feature branches at the real stage commits | branch list, commit log |
| Gradle build with wrapper committed, pinned versions, clean-clone `./gradlew build` | Wrapper 8.10.2 committed; all versions pinned; foojay resolver | `./gradlew clean build` in a fresh clone |
| CLI features: sub-commands, parsing, validation, explicit errors, persistence, ≥2 purposeful data structures | 10 commands; hand-written parser; sealed exceptions; JSON repository; tag index + rating `TreeSet` | `src/`, end-to-end demo |
| Tests covering domain and parsing, run by build, coverage as a build task | 68 JUnit 5 tests; JaCoCo HTML/XML; verification gate in `check` | `build/reports/jacoco/` |
| Static analysis in build, no unresolved findings, suppression note | detekt 0 findings, no suppressions | `build/reports/detekt/` |
| README in Markdown | `README.md` with all six required sections | file |
| Ten-minute live demonstration | `DEMO.md` script and Q&A | file |

## 2. Design

The application manages a personal reading list through ten CLI commands. `Book` is
immutable and carries an id, title, author, optional ISBN, normalised tags, a
lifecycle status, an optional rating, and timestamps. `ReadingList` is the aggregate
that owns the collection and its derived indexes. Three layers — CLI, domain,
persistence — keep rules in one place: the CLI parses and renders, the domain
decides, and persistence stores. Dependencies point inward only.

Two data structures exist for a concrete purpose, not to satisfy a checklist:

- a **tag inverted index** (`tag → set of book ids`) turns `list --tag` from a full
  scan into an O(1) key lookup and supplies tag counts for `stats`;
- a **rating-sorted `TreeSet`** (null ratings last, rating descending, then add
  time, then id) answers `--sort rating` and recommendations without per-query
  sorting.

Persistence is a JSON file behind a `BookRepository` interface. A `BookRecord` DTO
translates between wire format and domain objects so the domain has no serialization
framework dependency. Writes use a sibling temp file and `ATOMIC_MOVE`.

## 3. Toolchain decisions and justification

**Gradle wrapper + pinned versions.** A clean clone must build on a laboratory
machine without a preinstalled Gradle. Committing the wrapper and pinning every
dependency removes "works on my machine" drift. The wrapper jar was fetched from the
official Gradle repository and the distribution was verified against its published
SHA-256 checksum.

**JVM toolchain 17 + foojay resolver.** The development host ran JDK 25, which
Kotlin 1.9.24's compiler could not parse (`IllegalArgumentException: 25`). Pinning
the toolchain to 17 fixed the local build, and the foojay resolver lets Gradle
provision a JDK 17 on machines that lack one — required for the clean-clone criterion.

**Hand-written parser.** The grammar has ten commands with single-value flags. A
hand-written parser is total (invalid input raises `ValidationError` before reaching
the domain), fully testable, and adds no dependency to pin.

**JUnit 5 + JaCoCo.** Tests were written alongside each layer. `check` depends on
`jacocoTestCoverageVerification` with an 85% line floor, so a coverage regression
fails the build rather than passing silently.

**detekt with `maxIssues: 0`.** Findings were resolved by refactoring — extracting
rendering and parsing helpers, narrowing caught exceptions, introducing named
constants, wrapping long lines. **No suppression was used**, so there is no
suppression to justify.

**Explicit error model.** All expected failures are sealed `ReadingListException`
subclasses. `Main` converts them into one readable message and a non-zero exit code;
no stack trace reaches the user.

## 4. Results

| Check | Result |
|---|---|
| `./gradlew clean build` | PASS |
| Tests | 68 passed |
| detekt findings | 0 |
| Line coverage | 94.4% |
| Instruction coverage | 90.9% |
| Branch coverage | 88.6% |
| Method coverage | 91.5% |
| Clean-clone build | PASS (verified in a fresh clone) |
| End-to-end CLI | add, list, filter, lifecycle, rate, tag, search, stats, remove, persistence across JVMs |

Coverage rose from 76.4% to 94.4% after adding boundary tests for validation,
duplicate detection, unknown ids, parser failures, empty results, malformed JSON and
bad timestamps. Three real defects were caught by tests and fixed: unnormalised tag
keys, double-deduplication in `stats`, and an incorrect ranking expectation. All
three are recorded in `PROJECT_RECORD.md`.

## 5. Process and toolchain reflection

Work proceeded in five development stages: build baseline → domain model → CLI and
persistence → tests and analysis → documentation and delivery. Each stage ended with
a green build and a commit whose message states the decision and its reason, so the
history reads as a narrative. `BRANCHING_MODEL.md` defines `main` as the protected
baseline and `feature/*` branches as the unit of work; the four feature branches
mark the four development stages, created at the real stage commits rather than
retroactively invented. `PROJECT_RECORD.md` was updated at the end of each stage with decisions, reasons and
the state of each toolchain piece.

The toolchain changed the working method in three ways. First, the wrapper and
coverage gate made "it builds" an objective, repeatable claim instead of an
assumption. Second, detekt's function-count rule pushed rendering and parsing into
separate files, producing a cleaner layering than I would have chosen alone. Third,
writing tests next to each layer surfaced defects within minutes that would
otherwise have appeared during the demo. The main friction was environmental — a
proxy that blocked direct downloads and a JDK 25 compiler incompatibility — both
resolved by documented, reproducible steps rather than local workarounds.

## 6. Known limitations

- Concurrent multi-process writes are out of scope; the CLI is single-user. The
  atomic write prevents truncation on crash but does not implement file locking.
- Four feature branches exist on the remote at the real stage commits, but the work
  reached `main` as direct stage commits rather than reviewed pull requests, so the
  branch history records stages rather than review. A pull-request review is adopted
  from the first day of the team assignment.
- `demo-books.json` is a temporary runtime artefact and is not part of the delivery.

## 7. References

- Kotlin documentation — https://kotlinlang.org/docs/home.html
- Gradle wrapper — https://docs.gradle.org/current/userguide/gradle_wrapper.html
- kotlinx.serialization — https://github.com/Kotlin/kotlinx.serialization
- JUnit 5 — https://junit.org/junit5/docs/current/user-guide/
- JaCoCo — https://www.jacoco.org/jacoco/trunk/doc/
- detekt — https://detekt.dev/docs/introduction

External libraries are limited to kotlinx.serialization, JUnit 5, JaCoCo and detekt,
each pinned in `build.gradle.kts`. No third-party CLI library is used.
