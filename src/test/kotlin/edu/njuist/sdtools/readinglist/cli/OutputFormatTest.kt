package edu.njuist.sdtools.readinglist.cli

import edu.njuist.sdtools.readinglist.domain.Book
import edu.njuist.sdtools.readinglist.domain.BookId
import edu.njuist.sdtools.readinglist.domain.ReadingStatus
import edu.njuist.sdtools.readinglist.domain.ReadingStats
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant

class OutputFormatTest {

    private fun book(tags: Set<String> = emptySet(), rating: Int? = null) = Book(
        id = BookId("abc123"),
        title = "Title",
        author = "Author",
        tags = tags,
        status = ReadingStatus.READ,
        rating = rating,
        addedAt = Instant.parse("2026-01-01T00:00:00Z"),
    )

    @Test
    fun `renderBook shows placeholders for empty tags and rating`() {
        val line = renderBook(book())
        assertTrue(line.contains("tags=-"))
        assertTrue(line.contains("rating=-"))
    }

    @Test
    fun `renderBook sorts tags and shows rating`() {
        val line = renderBook(book(tags = setOf("z", "a"), rating = 4))
        assertTrue(line.contains("tags=a,z"))
        assertTrue(line.contains("rating=4/5"))
    }

    @Test
    fun `renderStats shows none when there are no tags`() {
        val text = renderStats(ReadingStats(0, emptyMap(), null, emptyMap()))
        assertTrue(text.contains("average rating: n/a"))
        assertTrue(text.contains("tags: none"))
    }

    @Test
    fun `renderStats orders tags by frequency`() {
        val stats = ReadingStats(
            total = 2,
            byStatus = mapOf(ReadingStatus.READ to 2),
            averageRating = 4.5,
            tagCounts = mapOf("a" to 1, "b" to 3),
        )
        val text = renderStats(stats)
        assertTrue(text.contains("average rating: 4.50"))
        assertTrue(text.indexOf("b(3)") < text.indexOf("a(1)"))
    }

    @Test
    fun `renderBook includes id and status`() {
        val line = renderBook(book())
        assertTrue(line.contains("abc123"))
        assertTrue(line.contains("READ"))
        assertEquals(line, renderBook(book()))
    }
}
