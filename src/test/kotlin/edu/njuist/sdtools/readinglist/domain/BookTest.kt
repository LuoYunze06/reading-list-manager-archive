package edu.njuist.sdtools.readinglist.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.time.Instant

private val T0: Instant = Instant.parse("2026-01-01T00:00:00Z")

class BookTest {

    private fun book(
        id: String = "a",
        status: ReadingStatus = ReadingStatus.UNREAD,
        rating: Int? = null,
        addedAt: Instant = T0,
        finishedAt: Instant? = null,
    ) = Book(
        id = BookId(id),
        title = "Title",
        author = "Author",
        status = status,
        rating = rating,
        addedAt = addedAt,
        finishedAt = finishedAt,
    )

    @Test
    fun `rejects blank author`() {
        assertThrows(IllegalArgumentException::class.java) {
            Book(BookId("a"), title = "Title", author = " ")
        }
    }

    @Test
    fun `rejects rating outside allowed range`() {
        assertThrows(IllegalArgumentException::class.java) { book("a", rating = -1) }
        assertThrows(IllegalArgumentException::class.java) { book("a", rating = 99) }
    }

    @Test
    fun `rejects finishedAt preceding addedAt`() {
        assertThrows(IllegalArgumentException::class.java) {
            book("a", addedAt = T0, finishedAt = T0.minusSeconds(1))
        }
    }

    @Test
    fun `start marks an unread book as reading`() {
        assertEquals(ReadingStatus.READING, book("a").start().status)
    }

    @Test
    fun `finish rejects a book already read`() {
        val read = book("a", status = ReadingStatus.READ, rating = 3)
        assertThrows(InvalidStateChange::class.java) { read.finish() }
    }

    @Test
    fun `finish keeps the previous rating when none is supplied`() {
        val read = book("a", status = ReadingStatus.READING, rating = 4)
        assertEquals(4, read.finish().rating)
    }

    @Test
    fun `rate rejects books that are not read`() {
        assertThrows(InvalidStateChange::class.java) { book("a").rate(5) }
        assertThrows(InvalidStateChange::class.java) {
            book("a", status = ReadingStatus.READING).rate(5)
        }
    }

    @Test
    fun `withTags normalises and drops blank tags`() {
        val updated = book("a").withTags(setOf(" Kotlin ", "FP", "  "))
        assertEquals(setOf("kotlin", "fp"), updated.tags)
    }

    @Test
    fun `normalizeTags is idempotent`() {
        val once = Book.normalizeTags(listOf(" Kotlin ", "kotlin", " "))
        assertEquals(setOf("kotlin"), once)
        assertEquals(once, Book.normalizeTags(once))
    }
}
