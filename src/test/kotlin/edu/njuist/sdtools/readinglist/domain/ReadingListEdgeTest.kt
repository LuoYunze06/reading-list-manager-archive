package edu.njuist.sdtools.readinglist.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class ReadingListEdgeTest {

    private fun book(id: String, title: String = "Title $id", isbn: String? = null) = Book(
        id = BookId(id),
        title = title,
        author = "Author",
        isbn = isbn,
    )

    @Test
    fun `find returns null for a missing id while require throws`() {
        val list = ReadingList()
        assertNull(list.find(BookId("missing")))
        assertThrows(BookNotFound::class.java) { list.require(BookId("missing")) }
    }

    @Test
    fun `add rejects a duplicate id`() {
        val list = ReadingList()
        list.add(book("a"))
        assertThrows(ValidationError::class.java) { list.add(book("a")) }
    }

    @Test
    fun `add rejects a duplicate isbn`() {
        val list = ReadingList()
        list.add(book("a", isbn = "978-0"))
        assertThrows(DuplicateBook::class.java) { list.add(book("b", isbn = "978-0")) }
    }

    @Test
    fun `update rejects an unknown id`() {
        val list = ReadingList()
        assertThrows(BookNotFound::class.java) { list.update(book("ghost")) }
    }

    @Test
    fun `remove rejects an unknown id`() {
        val list = ReadingList()
        assertThrows(BookNotFound::class.java) { list.remove(BookId("ghost")) }
    }

    @Test
    fun `replaceAll rejects duplicate ids`() {
        val list = ReadingList()
        assertThrows(ValidationError::class.java) {
            list.replaceAll(listOf(book("a"), book("a")))
        }
    }

    @Test
    fun `byStatus partitions the collection`() {
        val list = ReadingList()
        list.add(book("a"))
        list.add(book("b").start())
        list.add(book("c").start().finish(4))
        assertEquals(1, list.byStatus(ReadingStatus.UNREAD).size)
        assertEquals(1, list.byStatus(ReadingStatus.READING).size)
        assertEquals(1, list.byStatus(ReadingStatus.READ).size)
    }

    @Test
    fun `byTag with a blank tag returns no results`() {
        val list = ReadingList()
        list.add(book("a").withTags(setOf("kotlin")))
        assertEquals(0, list.byTag("   ").size)
    }

    @Test
    fun `stats on an empty list reports no average rating`() {
        val stats = ReadingList().stats()
        assertEquals(0, stats.total)
        assertNull(stats.averageRating)
        assertEquals(0, stats.unread)
        assertEquals(0, stats.reading)
        assertEquals(0, stats.read)
    }
}
