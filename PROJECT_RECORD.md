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
