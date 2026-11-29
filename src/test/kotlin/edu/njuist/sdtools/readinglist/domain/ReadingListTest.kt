package edu.njuist.sdtools.readinglist.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant

class ReadingListTest {

    private fun book(
        id: String,
        title: String = "Title $id",
        rating: Int? = null,
        tags: Set<String> = emptySet(),
        addedAt: Instant = Instant.parse("2026-01-01T00:00:00Z"),
    ) = Book(
        id = BookId(id),
        title = title,
        author = "Author",
        rating = rating,
        tags = tags,
        addedAt = addedAt,
        status = if (rating != null) ReadingStatus.READ else ReadingStatus.UNREAD,
    )

    @Test
    fun `rejects blank title and invalid rating`() {
        assertThrows(IllegalArgumentException::class.java) {
            Book(BookId("a"), title = " ", author = "Author")
        }
        assertThrows(IllegalArgumentException::class.java) { book("a", rating = 6) }
    }

    @Test
    fun `lifecycle enforces valid transitions`() {
        val list = ReadingList()
        list.add(book("a"))

        val started = list.require(BookId("a")).start()
        list.update(started)
        assertEquals(ReadingStatus.READING, list.require(BookId("a")).status)

        val finished = list.require(BookId("a")).finish(rating = 4)
        list.update(finished)
        assertEquals(ReadingStatus.READ, list.require(BookId("a")).status)
        assertEquals(4, list.require(BookId("a")).rating)

        assertThrows(InvalidStateChange::class.java) { list.require(BookId("a")).finish() }
    }

    @Test
    fun `only read books can be rated`() {
        val unread = book("a")
        assertThrows(InvalidStateChange::class.java) { unread.rate(5) }
        assertEquals(5, book("b", rating = 3).rate(5).rating)
    }

    @Test
    fun `tag inverted index supports fast filtered lookup`() {
        val list = ReadingList()
        list.add(book("a", tags = setOf("Kotlin", " FP ")))
        list.add(book("b", tags = setOf("kotlin")))
        list.add(book("c", tags = setOf("testing")))

        assertEquals(setOf("kotlin", "fp", "testing"), list.stats().tagCounts.keys)
        assertEquals(2, list.byTag("KOTLIN").size)
        assertEquals(1, list.byTag("fp").size)
        assertEquals(0, list.byTag("missing").size)
        assertEquals(mapOf("kotlin" to 2, "fp" to 1, "testing" to 1), list.stats().tagCounts)
    }

    @Test
    fun `rating TreeSet serves ranked order without sorting on query`() {
        val list = ReadingList()
        list.add(book("a", rating = 3, addedAt = Instant.parse("2026-01-01T00:00:00Z")))
        list.add(book("b", rating = 5, addedAt = Instant.parse("2026-01-02T00:00:00Z")))
        list.add(book("c", rating = 3, addedAt = Instant.parse("2026-01-03T00:00:00Z")))
        list.add(book("d"))

        assertEquals(listOf("b", "a", "c", "d"), list.ranked().map { it.id.value })
    }

    @Test
    fun `updating a tag keeps inverted index consistent`() {
        val list = ReadingList()
        list.add(book("a", tags = setOf("old")))
        list.update(list.require(BookId("a")).withTags(setOf("new")))

        assertEquals(0, list.byTag("old").size)
        assertEquals(1, list.byTag("new").size)
        assertNull(list.stats().tagCounts["old"])
    }

    @Test
    fun `remove and replaceAll keep derived indexes in sync`() {
        val list = ReadingList()
        list.add(book("a", rating = 4, tags = setOf("x")))
        list.remove(BookId("a"))
        assertTrue(list.ranked().isEmpty())
        assertTrue(list.stats().tagCounts.isEmpty())

        list.replaceAll(listOf(book("b", rating = 2, tags = setOf("y"))))
        assertEquals(listOf("b"), list.ranked().map { it.id.value })
        assertEquals(1, list.byTag("y").size)
    }

    @Test
    fun `stats report status counts and average rating`() {
        val list = ReadingList()
        list.add(book("a"))
        list.add(book("b", rating = 4))
        list.add(book("c", rating = 2))

        val stats = list.stats()
        assertEquals(3, stats.total)
        assertEquals(1, stats.unread)
        assertEquals(0, stats.reading)
        assertEquals(2, stats.read)
        assertEquals(3.0, stats.averageRating)
    }
}
