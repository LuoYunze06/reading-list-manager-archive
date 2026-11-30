# Reading List Manager

A Kotlin command-line application for managing a personal reading list, developed as
Assignment 1 (individual) for Software Development Tools.

## Purpose

Track books to read, currently reading, and finished; organise them by tags; record
ratings; and query statistics. All data is persisted locally and the application is
operated entirely from the command line.

## Build and run

Prerequisites: a JDK 17 installation (or any JDK that Gradle can use to launch;
the Kotlin compiler is not compatible with JDK 25, so JDK 17 is recommended).

```bash
./gradlew build
./gradlew run --args="--help"
```

## Commands

```text
add <title> --author <author> [--isbn <isbn>] [--tags t1,t2]
list [--status UNREAD|READING|READ] [--tag <tag>] [--sort title|added|rating]
start <id> | finish <id> [--rating 1-5] | rate <id> --rating 1-5
tag <id> [--add t1,t2] [--remove t1,t2]
search <keyword> | stats | remove <id> | help
```

Data is stored at `~/.readinglist/books.json` by default. Set the
`READING_LIST_DATA` environment variable to use a different path.

The committed Gradle wrapper (8.10.2) is self-contained: `gradlew`,
`gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar` and
`gradle/wrapper/gradle-wrapper.properties`. A clean clone builds without a
locally installed Gradle. Dependency versions are pinned in `build.gradle.kts`.
The foojay resolver in `settings.gradle.kts` allows Gradle to provision a
matching JDK 17 automatically when the host has none.

## Toolchain

- Language: Kotlin 1.9.24, JVM toolchain 17
- Build: Gradle 8.10.2 (wrapper committed)
- Testing: JUnit 5; coverage report via `./gradlew jacocoTestReport`
- Static analysis: detekt via `./gradlew detekt`

See `BRANCHING_MODEL.md` for the branching strategy and `PROJECT_RECORD.md` for
weekly decisions and progress.
