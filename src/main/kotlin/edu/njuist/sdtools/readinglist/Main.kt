package edu.njuist.sdtools.readinglist

import edu.njuist.sdtools.readinglist.cli.CommandExecutor
import edu.njuist.sdtools.readinglist.cli.CommandParser
import edu.njuist.sdtools.readinglist.domain.ReadingList
import edu.njuist.sdtools.readinglist.domain.ReadingListException
import edu.njuist.sdtools.readinglist.domain.ValidationError
import edu.njuist.sdtools.readinglist.persistence.JsonFileRepository
import java.nio.file.Path

/**
 * Entry point. All expected failures are rendered as a single-readable message and
 * mapped to a non-zero exit code; no stack trace escapes to the user.
 */
fun main(args: Array<String>) {
    val dataFile = dataPath()
    val repository = JsonFileRepository(dataFile)
    val list = ReadingList()

    val exitCode = try {
        list.replaceAll(repository.load())
        val command = CommandParser().parse(args)
        println(CommandExecutor(list, repository).execute(command))
        EXIT_OK
    } catch (e: ReadingListException) {
        System.err.println("error: ${e.message}")
        EXIT_ERROR
    }
    System.exit(exitCode)
}

private fun dataPath(): Path {
    val override = System.getenv(ENV_DATA_FILE)?.takeIf { it.isNotBlank() }
    return if (override != null) {
        Path.of(override)
    } else {
        Path.of(System.getProperty("user.home"), ".readinglist", "books.json")
    }
}

private const val ENV_DATA_FILE = "READING_LIST_DATA"
private const val EXIT_OK = 0
private const val EXIT_ERROR = 1
