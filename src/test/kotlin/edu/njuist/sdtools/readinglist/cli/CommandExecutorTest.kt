package edu.njuist.sdtools.readinglist.cli

import edu.njuist.sdtools.readinglist.domain.BookId
import edu.njuist.sdtools.readinglist.domain.ReadingList
import edu.njuist.sdtools.readinglist.persistence.JsonFileRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

class CommandExecutorTest {

    @TempDir
    lateinit var temp: Path

    @Test
    fun `add then reload from disk keeps the book`() {
        val parser = CommandParser()
        val firstList = ReadingList()
        val repository = JsonFileRepository(temp.resolve("books.json"))
        firstList.replaceAll(repository.load())

        val output = CommandExecutor(firstList, repository).execute(
            parser.parse(arrayOf("add", "Clean Code", "--author", "Martin", "--tags", "oop")),
        )
        val id = output.substringAfter("added ").substringBefore("  ")

        val reloaded = ReadingList()
        reloaded.replaceAll(repository.load())
        assertEquals(1, reloaded.size)
        assertEquals("Clean Code", reloaded.require(BookId(id)).title)
        assertTrue(reloaded.require(BookId(id)).tags.contains("oop"))
    }

    @Test
    fun `finish with rating updates the book and persists`() {
        val parser = CommandParser()
        val repository = JsonFileRepository(temp.resolve("books.json"))
        val executor = CommandExecutor(ReadingList(), repository)

        executor.execute(parser.parse(arrayOf("add", "Title", "--author", "Author")))
        val list = ReadingList().apply { replaceAll(repository.load()) }
        val executor2 = CommandExecutor(list, repository)
        val id = list.all().single().id

        executor2.execute(parser.parse(arrayOf("start", id.value)))
        executor2.execute(parser.parse(arrayOf("finish", id.value, "--rating", "5")))

        val finalList = ReadingList().apply { replaceAll(repository.load()) }
        assertEquals(5, finalList.require(id).rating)
    }

    @Test
    fun `list by tag uses the inverted index after reload`() {
        val parser = CommandParser()
        val repository = JsonFileRepository(temp.resolve("books.json"))
        val executor = CommandExecutor(ReadingList(), repository)
        executor.execute(parser.parse(arrayOf("add", "A", "--author", "X", "--tags", "kotlin")))
        executor.execute(parser.parse(arrayOf("add", "B", "--author", "Y", "--tags", "java")))

        val list = ReadingList().apply { replaceAll(repository.load()) }
        val result = CommandExecutor(list, repository).execute(parser.parse(arrayOf("list", "--tag", "kotlin")))
        assertTrue(result.contains("A"))
        assertTrue(!result.contains("B"))
    }
}
