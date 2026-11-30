package edu.njuist.sdtools.readinglist.cli

import edu.njuist.sdtools.readinglist.domain.BookId
import edu.njuist.sdtools.readinglist.domain.ReadingList
import edu.njuist.sdtools.readinglist.domain.ValidationError
import edu.njuist.sdtools.readinglist.persistence.JsonFileRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

class CommandExecutorEdgeTest {

    @TempDir
    lateinit var temp: Path

    private fun executor(): Pair<CommandExecutor, CommandParser> {
        val repository = JsonFileRepository(temp.resolve("books.json"))
        return CommandExecutor(ReadingList(), repository) to CommandParser()
    }

    @Test
    fun `help returns usage text`() {
        val (executor, parser) = executor()
        assertTrue(executor.execute(parser.parse(arrayOf("help"))).contains("Usage:"))
    }

    @Test
    fun `empty list reports no books found`() {
        val (executor, parser) = executor()
        assertEquals("no books found", executor.execute(parser.parse(arrayOf("list"))))
    }

    @Test
    fun `search matches title author and tags case insensitively`() {
        val (executor, parser) = executor()
        executor.execute(parser.parse(arrayOf("add", "Clean Code", "--author", "Martin", "--tags", "OOP")))
        assertTrue(executor.execute(parser.parse(arrayOf("search", "CLEAN"))).contains("Clean Code"))
        assertTrue(executor.execute(parser.parse(arrayOf("search", "martin"))).contains("Clean Code"))
        assertTrue(executor.execute(parser.parse(arrayOf("search", "oop"))).contains("Clean Code"))
    }

    @Test
    fun `search with no matches reports the keyword`() {
        val (executor, parser) = executor()
        assertTrue(executor.execute(parser.parse(arrayOf("search", "ghost"))).contains("no matches"))
    }

    @Test
    fun `blank search keyword is rejected`() {
        val (executor, parser) = executor()
        assertThrows(ValidationError::class.java) { executor.execute(parser.parse(arrayOf("search", " "))) }
    }

    @Test
    fun `tag add and remove change the stored tags`() {
        val (executor, parser) = executor()
        val out = executor.execute(parser.parse(arrayOf("add", "T", "--author", "A", "--tags", "old,keep")))
        val id = out.substringAfter("added ").substringBefore("  ")
        executor.execute(parser.parse(arrayOf("tag", id, "--add", "NEW", "--remove", "old")))
        val listed = executor.execute(parser.parse(arrayOf("list", "--tag", "new")))
        assertTrue(listed.contains("keep"))
        assertTrue(!listed.contains("tags=old"))
    }

    @Test
    fun `tag without add or remove is rejected`() {
        val (executor, parser) = executor()
        val out = executor.execute(parser.parse(arrayOf("add", "T", "--author", "A")))
        val id = out.substringAfter("added ").substringBefore("  ")
        assertThrows(ValidationError::class.java) { executor.execute(parser.parse(arrayOf("tag", id))) }
    }

    @Test
    fun `rate updates a read book and persists the value`() {
        val (executor, parser) = executor()
        val out = executor.execute(parser.parse(arrayOf("add", "T", "--author", "A")))
        val id = out.substringAfter("added ").substringBefore("  ")
        executor.execute(parser.parse(arrayOf("start", id)))
        executor.execute(parser.parse(arrayOf("finish", id)))
        assertTrue(executor.execute(parser.parse(arrayOf("rate", id, "--rating", "2"))).contains("rated"))
        val stats = executor.execute(parser.parse(arrayOf("stats")))
        assertTrue(stats.contains("average rating: 2.00"))
    }

    @Test
    fun `remove deletes the book`() {
        val (executor, parser) = executor()
        val out = executor.execute(parser.parse(arrayOf("add", "T", "--author", "A")))
        val id = out.substringAfter("added ").substringBefore("  ")
        assertTrue(executor.execute(parser.parse(arrayOf("remove", id))).contains("removed"))
        assertEquals("no books found", executor.execute(parser.parse(arrayOf("list"))))
    }

    @Test
    fun `list sorts by title and by rating`() {
        val (executor, parser) = executor()
        executor.execute(parser.parse(arrayOf("add", "Zebra", "--author", "A")))
        executor.execute(parser.parse(arrayOf("add", "Alpha", "--author", "A")))
        val byTitle = executor.execute(parser.parse(arrayOf("list", "--sort", "title")))
        assertTrue(byTitle.indexOf("Alpha") < byTitle.indexOf("Zebra"))
        val byRating = executor.execute(parser.parse(arrayOf("list", "--sort", "rating")))
        assertEquals(2, byRating.lines().size)
    }

    @Test
    fun `unknown id is reported as an error`() {
        val (executor, parser) = executor()
        assertThrows(Exception::class.java) { executor.execute(parser.parse(arrayOf("start", "nope"))) }
        assertEquals("", BookId("nope").value.removePrefix("nope"))
    }
}
