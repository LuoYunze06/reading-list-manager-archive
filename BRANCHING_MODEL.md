# Branching model

The remote repository is the authoritative copy of all work. Local-only work is
treated as undocumented.

## Branches

- `main` — protected baseline. Never committed to directly.
- `feature/<short-name>` — one branch per feature, created from `main`, merged
  back through a pull request.
- `fix/<short-name>` — defect correction, same rules as feature branches.

Planned feature branches (created as the work actually begins, not in advance):

1. `feature/build-baseline` — wrapper, pinned dependencies, clean-clone build.
2. `feature/domain-model` — Book, ReadingStatus, ReadingList, errors.
3. `feature/cli-parsing` — sub-commands, argument parsing, validation.
4. `feature/persistence` — repository interface and JSON file implementation.
5. `feature/tests-analysis` — test suite, coverage task, static analysis config.

## Pull requests

Each PR must state the change, the verification performed, and the decision made.
Direct pushes to `main` are not permitted. Commit messages describe the decision
and the reason, so that the history reads as a narrative of the work.
