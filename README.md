# Reading List Manager

A Kotlin command-line application for managing a personal reading list. Developed as
Assignment 1 (individual) for Software Development Tools.

The grading emphasis of this assignment is the **toolchain** — a reproducible build,
automated tests, static analysis, and a traceable workflow — not application scale.
This repository is therefore organised so that every toolchain stage can be
verified from a clean clone with a single command.

## 1. Purpose and features

Track books to read, currently reading, and finished; organise them by tags; record
ratings; search; and query statistics. Data is persisted locally as JSON and the
application is operated entirely from the command line.

- Reading lifecycle: `UNREAD → READING → READ`, guarded by domain rules.
- Tags are normalised (trimmed, lowercased) at every entry point.
- Ratings are integers 1–5 and only readable books can be rated.
- Two purpose-built data structures: a tag inverted index and a rating-sorted set.

## 2. Build and run

Prerequisites: point `JAVA_HOME` at a JDK 17 installation. Gradle 8.10.2 cannot be
configured on a JDK 25 host (Kotlin 1.9.24 fails to parse Java 25), so the wrapper is
run on JDK 17; the JVM toolchain is pinned to 17 and the foojay resolver provisions
it automatically for compilation.

```bash
./gradlew build                       # compile, analyse, test, verify coverage
./gradlew run --args="help"           # print usage
./gradlew run --args="add 'Clean Code' --author Martin --tags oop,quality"
./gradlew run --args="list"
./gradlew run --args="stats"
```

The committed Gradle wrapper (8.10.2) is self-contained: `gradlew`, `gradlew.bat`,
`gradle/wrapper/gradle-wrapper.jar` and `gradle/wrapper/gradle-wrapper.properties`.
A clean clone builds without a locally installed Gradle. All dependency versions are
pinned in `build.gradle.kts`; no dynamic or `+` versions are used.

### Commands

```text
add <title> --author <author> [--isbn <isbn>] [--tags t1,t2]
list [--status UNREAD|READING|READ] [--tag <tag>] [--sort title|added|rating]
start <id> | finish <id> [--rating 1-5] | rate <id> --rating 1-5
tag <id> [--add t1,t2] [--remove t1,t2]
search <keyword> | stats | remove <id> | help
```

`id` values are 8-character UUID prefixes printed by `add` and `list`.

### Data location

Default: `~/.readinglist/books.json`. Set the `READING_LIST_DATA` environment
variable to override the path. Writes go to a sibling `.tmp` file and are moved into
place atomically, so an interrupted write cannot truncate the data file.

## 3. Architecture

Three layers, with dependencies pointing inward only:

```
CLI (cli/)          CommandParser -> Command -> CommandExecutor -> rendering
                          |                         |
                          v                         v
Domain (domain/)    Book, BookId, ReadingStatus, ReadingList, errors
                          ^
                          |
Persistence (persistence/)   BookRepository <- JsonFileRepository <- BookRecord DTO
```

- **Domain** owns all rules. `Book` is immutable — state changes return a new copy —
  so comparison keys never mutate while stored in a sorted set. `ReadingList` is the
  aggregate exposed to the upper layers; callers never touch the raw indexes.
- **CLI** parses arguments into typed `Command` values. Parsing is total: invalid
  input never reaches the domain. `Main` renders domain errors as one message and a
  non-zero exit code; no stack trace escapes to the user.
- **Persistence** speaks to the domain only through `BookRepository`. The
  `BookRecord` DTO isolates kotlinx.serialization from `Book`, keeping the domain
  framework-independent.

### The two purpose-built data structures

Both live in `domain/BookIndexes.kt`, are derived state, and are rebuilt by
`ReadingList.replaceAll` when a snapshot is loaded. They solve concrete query costs
rather than being decorative:

1. **Tag inverted index** — `Map<String, MutableSet<BookId>>`. Answers
   `list --tag` in O(1) key lookup instead of scanning every book; also feeds tag
   counts in `stats`. Tests verify that updates and removals keep it consistent.
2. **Rating-sorted `TreeSet`** — comparator: null ratings last, rating descending,
   then `addedAt`, then id. Serves `--sort rating` and recommendations without
   sorting on each query. Tests verify the exact ranked order including tie-breaks.

## 4. Testing and analysis

| Stage | Command | Result |
|---|---|---|
| Tests | `./gradlew test` | 68 JUnit 5 tests |
| Coverage | `./gradlew jacocoTestReport` | HTML + XML reports |
| Static analysis | `./gradlew detekt` | 0 findings, no suppressions |
| Full gate | `./gradlew build` | all the above + coverage verification |

Coverage report: `build/reports/jacoco/test/html/index.html`.
detekt report: `build/reports/detekt/detekt.html`.

Measured coverage after Day 4:

| Metric | Covered |
|---|---|
| Line | 94.4% |
| Instruction | 90.9% |
| Branch | 88.6% |
| Method | 91.5% |

`check` depends on `jacocoTestCoverageVerification` with an 85% line-coverage floor,
so a regression fails the build. detekt is configured in `config/detekt/detekt.yml`
with `maxIssues: 0` over the default rule set. All findings encountered during
development were resolved by refactoring (extracting helpers, narrowing caught
exceptions, named constants, wrapping long lines) — **no `@Suppress` was used**.

## 5. Toolchain reflection

- **Kotlin + Gradle wrapper**: the wrapper removes "works on my machine" drift.
  The main friction was a JDK 25 host: Kotlin 1.9.24's compiler could not parse it.
  Pinning the toolchain to 17 and adding the foojay resolver fixed both the local
  build and the clean-clone scenario.
- **JUnit 5 + JaCoCo**: tests were written alongside each layer rather than added
  at the end. This surfaced three real defects early — unnormalised tag keys,
  double-deduplication in `stats`, and a wrong ranking expectation — each recorded
  in `PROJECT_RECORD.md`.
- **detekt**: several `TooManyFunctions` findings forced a cleaner separation of
  rendering and parsing helpers. Though initially annoying, the rule produced a
  better layering (`OutputFormat.kt`, top-level parser helpers).
- **Git workflow**: a feature branch is created when a stage begins and marks the
  commit that closes it; commit messages state the decision and reason so the
  history reads as a narrative. `BRANCHING_MODEL.md` documents the model.

## 6. References

- Kotlin documentation — https://kotlinlang.org/docs/home.html
- Gradle wrapper documentation — https://docs.gradle.org/current/userguide/gradle_wrapper.html
- kotlinx.serialization guide — https://github.com/Kotlin/kotlinx.serialization/blob/master/docs/serialization-guide.md
- JUnit 5 user guide — https://junit.org/junit5/docs/current/user-guide/
- JaCoCo — https://www.jacoco.org/jacoco/trunk/doc/
- detekt — https://detekt.dev/docs/introduction

No third-party CLI library is used; argument parsing is hand-written. All external
libraries are declared with pinned versions in `build.gradle.kts`.

See `BRANCHING_MODEL.md` for the branching strategy, `PROJECT_RECORD.md` for the
decisions recorded at each stage, `REPORT.md` for the submitted report, and `DEMO.md` for the demo script.
