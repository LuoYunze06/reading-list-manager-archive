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
  drafted; wrapper and first clean-clone verification pending.
- Outstanding: GitHub write permission for the connector is unavailable, so the
  remote repository has not been created yet. Local skeleton built first.
