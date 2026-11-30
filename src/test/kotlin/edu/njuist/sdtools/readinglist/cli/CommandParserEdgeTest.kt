package edu.njuist.sdtools.readinglist.cli

import edu.njuist.sdtools.readinglist.domain.BookId
import edu.njuist.sdtools.readinglist.domain.ReadingStatus
import edu.njuist.sdtools.readinglist.domain.ValidationError
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class CommandParserEdgeTest {

    private val parser = CommandParser()

    @Test
    fun `help aliases all parse to Help`() {
        assertEquals(Command.Help, parser.parse(arrayOf("--help")))
        assertEquals(Command.Help, parser.parse(arrayOf("-h")))
    }

    @Test
    fun `add without isbn leaves it null`() {
        val command = parser.parse(arrayOf("add", "T", "--author", "A")) as Command.Add
        assertNull(command.isbn)
        assertEquals(emptyList<String>(), command.tags)
    }

    @Test
    fun `list uses added as the default sort`() {
        val command = parser.parse(arrayOf("list")) as Command.ListBooks
        assertEquals(SortKey.ADDED, command.sort)
        assertNull(command.status)
        assertNull(command.tag)
    }

    @Test
    fun `rejects unknown sort key`() {
        assertThrows(ValidationError::class.java) { parser.parse(arrayOf("list", "--sort", "popular")) }
    }

    @Test
    fun `rejects duplicate options`() {
        assertThrows(ValidationError::class.java) {
            parser.parse(arrayOf("add", "T", "--author", "A", "--author", "B"))
        }
    }

    @Test
    fun `rejects unexpected positional arguments`() {
        assertThrows(ValidationError::class.java) {
            parser.parse(arrayOf("add", "T", "--author", "A", "stray"))
        }
    }

    @Test
    fun `rejects blank id`() {
        assertThrows(ValidationError::class.java) { parser.parse(arrayOf("start", " ")) }
        assertThrows(ValidationError::class.java) { parser.parse(arrayOf("start", "--author")) }
    }

    @Test
    fun `finish without rating parses a null rating`() {
        val command = parser.parse(arrayOf("finish", "abc")) as Command.Finish
        assertEquals(BookId("abc"), command.id)
        assertNull(command.rating)
    }

    @Test
    fun `rate without rating is rejected`() {
        assertThrows(ValidationError::class.java) { parser.parse(arrayOf("rate", "abc")) }
    }

    @Test
    fun `parses start search and remove`() {
        assertEquals(BookId("abc"), (parser.parse(arrayOf("start", "abc")) as Command.Start).id)
        assertEquals("key", (parser.parse(arrayOf("search", "key")) as Command.Search).keyword)
        assertEquals(BookId("abc"), (parser.parse(arrayOf("remove", "abc")) as Command.Remove).id)
        assertEquals(ReadingStatus.UNREAD, ReadingStatus.valueOf("UNREAD"))
    }
}
