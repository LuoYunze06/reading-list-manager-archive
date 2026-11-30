package edu.njuist.sdtools.readinglist.persistence

import edu.njuist.sdtools.readinglist.domain.Book
import edu.njuist.sdtools.readinglist.domain.BookId
import edu.njuist.sdtools.readinglist.domain.ReadingStatus
import edu.njuist.sdtools.readinglist.domain.ValidationError
import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.format.DateTimeParseException

/**
 * Wire format for persistence. Kept separate from [Book] so the domain layer has no
 * dependency on a serialisation framework. Instants are stored as ISO-8601 strings;
 * status is stored by its enum name.
 */
@Serializable
data class BookRecord(
    val id: String,
    val title: String,
    val author: String,
    val isbn: String? = null,
    val tags: Set<String> = emptySet(),
    val status: String,
    val rating: Int? = null,
    val addedAt: String,
    val finishedAt: String? = null,
)

fun Book.toRecord(): BookRecord = BookRecord(
    id = id.value,
    title = title,
    author = author,
    isbn = isbn,
    tags = tags,
    status = status.name,
    rating = rating,
    addedAt = addedAt.toString(),
    finishedAt = finishedAt?.toString(),
)

fun BookRecord.toBook(): Book {
    val status = try {
        ReadingStatus.valueOf(this.status)
    } catch (_: IllegalArgumentException) {
        throw ValidationError("unknown reading status '$status' in stored data")
    }
    return Book(
        id = BookId(id),
        title = title,
        author = author,
        isbn = isbn,
        tags = tags,
        status = status,
        rating = rating,
        addedAt = parseInstant(addedAt, "addedAt"),
        finishedAt = finishedAt?.let { parseInstant(it, "finishedAt") },
    )
}

private fun parseInstant(value: String, field: String): Instant = try {
    Instant.parse(value)
} catch (e: DateTimeParseException) {
    throw ValidationError("invalid $field timestamp '$value' in stored data")
}
