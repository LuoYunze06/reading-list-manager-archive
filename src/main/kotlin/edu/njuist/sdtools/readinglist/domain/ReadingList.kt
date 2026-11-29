package edu.njuist.sdtools.readinglist.domain

/**
 * In-memory aggregate over books. Storage-independent: the CLI and persistence
 * layers talk to this class, never to the raw indexes.
 */
class ReadingList {
    private val books = LinkedHashMap<BookId, Book>()
    private val indexes = BookIndexes()

    val size: Int get() = books.size

    fun add(book: Book) {
        if (books.containsKey(book.id)) {
            throw ValidationError("book id already exists: ${book.id}")
        }
        book.isbn?.let { isbn ->
            if (books.values.any { it.isbn == isbn }) throw DuplicateBook(isbn)
        }
        books[book.id] = book
        indexes.add(book)
    }

    fun find(id: BookId): Book? = books[id]

    fun require(id: BookId): Book = books[id] ?: throw BookNotFound(id)

    fun update(book: Book) {
        if (!books.containsKey(book.id)) throw BookNotFound(book.id)
        indexes.remove(books.getValue(book.id))
        books[book.id] = book
        indexes.add(book)
    }

    fun remove(id: BookId): Book {
        val book = books.remove(id) ?: throw BookNotFound(id)
        indexes.remove(book)
        return book
    }

    /** O(1) tag lookup through the inverted index. */
    fun byTag(tag: String): List<Book> {
        val key = Book.normalizeTags(listOf(tag)).firstOrNull() ?: return emptyList()
        return indexes.byTag(key).mapNotNull { books[it] }
    }

    fun byStatus(status: ReadingStatus): List<Book> =
        books.values.filter { it.status == status }

    /** Ranked view served directly by the TreeSet. */
    fun ranked(): List<Book> = indexes.ranked()

    fun all(): List<Book> = books.values.toList()

    /** Rebuild derived indexes from a persisted snapshot. */
    fun replaceAll(entries: Collection<Book>) {
        books.clear()
        indexes.clear()
        entries.forEach { book ->
            if (books.containsKey(book.id)) throw ValidationError("duplicate id in data: ${book.id}")
            books[book.id] = book
            indexes.add(book)
        }
    }
}

fun ReadingList.stats(): ReadingStats {
    val books = all()
    val rated = books.mapNotNull { it.rating }
    return ReadingStats(
        total = books.size,
        byStatus = ReadingStatus.entries.associateWith { status ->
            books.count { it.status == status }
        },
        averageRating = if (rated.isEmpty()) null else rated.average(),
        tagCounts = books.flatMap { Book.normalizeTags(it.tags) }.groupingBy { it }.eachCount(),
    )
}

data class ReadingStats(
    val total: Int,
    val byStatus: Map<ReadingStatus, Int>,
    val averageRating: Double?,
    val tagCounts: Map<String, Int>,
) {
    val unread: Int get() = byStatus[ReadingStatus.UNREAD] ?: 0
    val reading: Int get() = byStatus[ReadingStatus.READING] ?: 0
    val read: Int get() = byStatus[ReadingStatus.READ] ?: 0
}
