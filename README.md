# Reading List Manager

A Kotlin command-line application for managing a personal reading list, developed as
Assignment 1 (individual) for Software Development Tools.

## Purpose

Track books to read, currently reading, and finished; organise them by tags; record
ratings; and query statistics. All data is persisted locally and the application is
operated entirely from the command line.

## Build and run

```bash
./gradlew build
./gradlew run --args="--help"
```

A clean clone on a laboratory machine must build successfully with the committed
Gradle wrapper. Dependency versions are pinned in `build.gradle.kts`.

## Toolchain

- Language: Kotlin 1.9.24, JVM toolchain 17
- Build: Gradle (wrapper committed)
- Testing: JUnit 5; coverage report via `./gradlew jacocoTestReport`
- Static analysis: detekt via `./gradlew detekt`

See `BRANCHING_MODEL.md` for the branching strategy and `PROJECT_RECORD.md` for
weekly decisions and progress.
