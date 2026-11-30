package edu.njuist.sdtools.readinglist.cli

import edu.njuist.sdtools.readinglist.domain.ReadingStatus
import edu.njuist.sdtools.readinglist.domain.ValidationError
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class CommandParserTest {

    private val parser = CommandParser()

    @Test
    fun `parses add with options`() {
        val command = parser.parse(
            arrayOf("add", "Clean Code", "--author", "Martin", "--tags", "fp, oop", "--isbn", "9780132350884"),
        ) as Command.Add
        assertEquals("Clean Code", command.title)
        assertEquals("Martin", command.author)
        assertEquals(listOf("fp", "oop"), command.tags)
        assertEquals("9780132350884", command.isbn)
    }

    @Test
    fun `parses list filters and sort`() {
        val command = parser.parse(
            arrayOf("list", "--status", "reading", "--tag", "kotlin", "--sort", "rating"),
        ) as Command.ListBooks
        assertEquals(ReadingStatus.READING, command.status)
        assertEquals("kotlin", command.tag)
        assertEquals(SortKey.RATING, command.sort)
    }

    @Test
    fun `rejects unknown command and missing option value`() {
        assertThrows(ValidationError::class.java) { parser.parse(arrayOf("frobnicate")) }
        assertThrows(ValidationError::class.java) { parser.parse(arrayOf("add", "Title")) }
        assertThrows(ValidationError::class.java) {
            parser.parse(arrayOf("add", "Title", "--author", "--tags", "x"))
        }
    }

    @Test
    fun `rejects invalid enum and rating values`() {
        assertThrows(ValidationError::class.java) {
            parser.parse(arrayOf("list", "--status", "ARCHIVED"))
        }
        assertThrows(ValidationError::class.java) {
            parser.parse(arrayOf("rate", "abc", "--rating", "9"))
        }
        assertThrows(ValidationError::class.java) {
            parser.parse(arrayOf("rate", "abc", "--rating", "many"))
        }
    }

    @Test
    fun `parses mutation commands`() {
        assertEquals(Command.Stats, parser.parse(arrayOf("stats")))
        assertEquals(Command.Help, parser.parse(emptyArray()))
        val tag = parser.parse(arrayOf("tag", "abc", "--add", "a,b", "--remove", "c")) as Command.Tag
        assertEquals(listOf("a", "b"), tag.add)
        assertEquals(listOf("c"), tag.remove)
        assertEquals(4, (parser.parse(arrayOf("finish", "abc", "--rating", "4")) as Command.Finish).rating)
    }
}
