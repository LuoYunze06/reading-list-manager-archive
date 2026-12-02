# Branching model

The remote repository is the authoritative copy of all work. Local-only work is
treated as undocumented.

## Branches

- `main` — protected baseline. Work lands here as one commit per stage, and only
  after a green build.
- `feature/<short-name>` — one branch per stage, created from `main`, kept at the
  commit that closes the stage.
- `fix/<short-name>` — defect correction, same rules as feature branches.

Feature branches (created as the work actually began, not in advance):

1. `feature/build-baseline` — wrapper, pinned dependencies, clean-clone build.
2. `feature/domain-model` — Book, ReadingStatus, ReadingList, errors.
3. `feature/cli-persistence` — sub-commands, argument parsing, validation, the
   repository interface and JSON implementation (CLI and persistence were developed
   in one branch rather than two).
4. `feature/tests-analysis` — test suite, coverage task, static analysis config.

## Merge policy

Work lands on `main` as one commit per stage, and only after `./gradlew clean build`
passes locally. Each commit message states the change, the verification performed and
the decision made; each feature branch marks the commit that closed its stage, so the
branch list and the commit log describe the same sequence. Unverified work is never
pushed to `main`.

For this individual assignment the review step was a local one — reading the diff and
the build report before committing. A formal pull-request review is adopted from the
first day of the team assignment. Commit messages describe the decision
and the reason, so that the history reads as a narrative of the work.
