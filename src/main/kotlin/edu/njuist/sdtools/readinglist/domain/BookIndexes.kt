package edu.njuist.sdtools.readinglist.domain

import java.time.Instant
import java.util.TreeSet

/**
 * Purpose-built indexes over the book collection. Both are derived state and are
 * rebuilt by [replaceAll] when the repository loads a snapshot.
 */
class BookIndexes {
    /** Inverted index: normalised tag -> ids carrying it. O(1) tag lookup. */
    private val tagIndex = HashMap<String, MutableSet<BookId>>()

    /** Rating-sorted set: rating desc, addedAt asc, id. Ranked queries need no sort. */
    private val byRating = TreeSet(RATING_ORDER)

    fun add(book: Book) {
        normalizedTags(book).forEach { tag -> tagIndex.getOrPut(tag) { HashSet() }.add(book.id) }
        byRating.add(book)
    }

    fun remove(book: Book) {
        normalizedTags(book).forEach { tag ->
            val ids = tagIndex[tag] ?: return@forEach
            ids.remove(book.id)
            if (ids.isEmpty()) tagIndex.remove(tag)
        }
        byRating.remove(book)
    }

    fun byTag(tag: String): Set<BookId> = tagIndex[tag].orEmpty()

    fun ranked(): List<Book> = byRating.toList()

    fun clear() {
        tagIndex.clear()
        byRating.clear()
    }

    private fun normalizedTags(book: Book): Set<String> = Book.normalizeTags(book.tags)

    private companion object {
        val RATING_ORDER = compareBy<Book> { it.rating == null }
            .thenByDescending { it.rating ?: 0 }
            .thenBy { it.addedAt }
            .thenBy { it.id.value }
    }
}
