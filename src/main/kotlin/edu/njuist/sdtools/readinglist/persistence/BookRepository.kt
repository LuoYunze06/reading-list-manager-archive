package edu.njuist.sdtools.readinglist.persistence

import edu.njuist.sdtools.readinglist.domain.Book

/** Storage boundary. The domain and CLI depend only on this interface. */
interface BookRepository {
    fun load(): List<Book>
    fun save(books: Collection<Book>)
}
