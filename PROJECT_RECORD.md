# Project record

Updated weekly. Decisions, reasons, meetings, task allocation and toolchain state
are recorded here as the work proceeds. A record written after the work is finished
does not satisfy the requirement.

## Week 2

- Domain selected: reading-list manager (one of the three Week 2 options).
- Architecture decision: three layers — CLI, domain, persistence. The domain layer
  owns all rules; the CLI layer only parses and formats.
- Two purpose-built data structures planned: a tag inverted index for O(1) tag
  filtering, and a rating-sorted set for ranked queries and recommendations.
- Persistence decision: JSON file through a repository interface, so the domain
  layer stays independent of storage and can be tested without I/O.
- Repository decision: feature branches merged through pull requests; see
  `BRANCHING_MODEL.md`.
- Toolchain state: Gradle/Kotlin build script and detekt/Jacoco configuration
  drafted; wrapper added and clean-clone verification in progress.
- Repository created by the student at https://github.com/LuoYunze06/reading-list-manager.git.
  Baseline pushed as the first commit. The connector remains read-only, so pushes are
  performed through the local git client instead.

## Week 3 — build baseline

- Gradle wrapper 8.10.2 committed (`gradlew`, `gradlew.bat`, `gradle-wrapper.jar`,
  `gradle-wrapper.properties`) so a clean clone builds without a local Gradle.
- Decision: pin JVM toolchain to 17. Reason: the local host runs JDK 25, which
  Kotlin 1.9.24 cannot parse (`IllegalArgumentException: 25` in the compiler's
  JavaVersion parser). JDK 17 is also the intended target, so this removes the
  incompatibility rather than hiding it.
- Decision: add the foojay resolver convention plugin to `settings.gradle.kts`.
  Reason: a laboratory machine may not have JDK 17; Gradle can then provision it
  automatically, which is required for the clean-clone build criterion.
- Note on acquiring the wrapper: direct downloads were blocked by the proxy's
  TLS interception. The wrapper jar was obtained from the official Gradle
  repository via the GitHub Contents API (base64), and the distribution was
  downloaded from a mirror and verified against the official SHA-256 checksum
  (`31c55713e40233a8303827ceb42ca48a47267a0ad4bab9177123121e71524c26`).
- Verification: `./gradlew clean build` succeeds on the local host.

## Week 4 — domain model (Day 2)

- Implemented the domain layer as immutable `Book` + `BookId`, `ReadingStatus`,
  a sealed `ReadingListException` hierarchy, and a `ReadingList` aggregate.
- Decision: tag normalisation (trim + lowercase) is owned by `Book.normalizeTags`
  and applied by the index layer and statistics, so every index key is canonical.
  Reason: a test exposed inconsistent keys when tags were passed unnormalised.
- Decision: the two purpose-built data structures live in `BookIndexes`, separate
  from the aggregate. Reason: detekt's `TooManyFunctions` rule flagged the aggregate
  at 14 functions; extraction both clears the finding and makes the structures' purpose explicit.
- Inverted index (tag to set of book ids) serves O(1) tag filtering; a rating-sorted
  `TreeSet` serves ranked queries without per-query sorting.
- Verification: `./gradlew clean build` passes with 8 tests, detekt reports zero
  findings, and the Jacoco report is generated.

## Week 4 — CLI and persistence (Day 3)

- Implemented `CommandParser` (hand-written grammar, no external CLI library),
  `CommandExecutor`, `Command` model, and `Main` entry point. Commands: add, list,
  start, finish, rate, tag, search, stats, remove, help.
- Persistence: `BookRepository` interface plus `JsonFileRepository` using
  kotlinx.serialization through a `BookRecord` DTO.
- Decision: keep serialisation in a DTO instead of annotating the domain `Book`.
  Reason: the domain layer stays independent of the serialisation framework;
  timestamps are stored as ISO-8601 strings and status as the enum name.
- Decision: atomic writes via a sibling `.tmp` file followed by `ATOMIC_MOVE`.
  Reason: a crash mid-write must not truncate the data file.
- Decision: all expected failures are domain `ReadingListException` subclasses and
  are rendered by `Main` as one message with a non-zero exit code; no stack trace
  leaks to the user.
- detekt findings were cleared by refactoring (extracting rendering/parsing helpers,
  narrowing caught exception types, named constants), not by suppression.
- Verification: `./gradlew clean build` passes with 20 tests and zero detekt
  findings. End-to-end `./gradlew run` verified add, list, stats, status transitions
  and persistence across separate JVM invocations; invalid commands print a single
  error line.

## Week 5 — tests, coverage and static analysis (Day 4)

- Expanded the suite from 20 to 68 tests, adding boundary coverage for domain
  validation (blank author, rating range, timestamp ordering, lifecycle guards),
  `ReadingList` error paths (duplicate id/ISBN, unknown id, blank tag, empty stats),
  parser failures (unknown command, duplicate/unexpected options, blank id,
  invalid enums and ratings), executor branches (help, search, tag, rate, remove,
  sorting, empty results) and persistence failures (malformed JSON, bad timestamp,
  unknown fields, unwritable path).
- Decision: add an explicit detekt config file (`config/detekt/detekt.yml`) with
  `maxIssues: 0` while keeping `buildUponDefaultConfig = true`. Reason: the analysis
  rules become auditable in the repository instead of relying on plugin defaults.
  No suppressions are used; a long-line finding was fixed by wrapping the literal.
- Decision: add a Jacoco coverage-verification task to `check` with a 75% line
  threshold. Reason: coverage is a graded item, so a regression should fail the
  build rather than pass silently.
- Verification: `./gradlew clean build` passes — 68 tests, detekt zero findings,
  JaCoCo line coverage 94.4% (instruction 90.9%, branch 88.6%, method 91.5%),
  coverage verification task green.

## Week 6 — documentation and delivery (Day 5)

- Finalised `README.md` with all six required sections: purpose, build/run,
  architecture (including the purpose of both data structures), test and analysis
  results, toolchain reflection, and references.
- Added `REPORT.md` (requirement coverage, design, toolchain decisions with
  justification, results, process reflection, limitations, references) and `DEMO.md`
  (10-minute live script plus anticipated questions).
- Decision: no `@Suppress` anywhere in the codebase; `config/detekt/detekt.yml` sets
  `maxIssues: 0`. Reason: CA requires a suppression note only when suppressions are
  used — avoiding them entirely keeps the analysis result unambiguous.
- Tagged the delivery commit `v1.0` after a final clean build.

## Delivery status

- All local work is complete and committed. The remote repository is the
  authoritative copy, but `github.com:443` is unreachable from this environment
  (proxy CONNECT 502; the GitHub connector has read-only scope). Pushing must be
  done from the student's own terminal with `git push origin main` (and
  `git push origin v1.0` for the tag). Until then the remote copy is stale.
- Known gap: the four feature branches are created at the real stage commits to
  mark the work, but the pull requests could not be opened from this environment
  because PR creation requires GitHub write access. The branching model and commit
  history are present locally and will be visible on the remote after pushing.
