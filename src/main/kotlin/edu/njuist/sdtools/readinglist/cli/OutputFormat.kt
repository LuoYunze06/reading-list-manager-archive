package edu.njuist.sdtools.readinglist.cli

import edu.njuist.sdtools.readinglist.domain.Book
import edu.njuist.sdtools.readinglist.domain.ReadingStats
import java.util.Locale

/** Rendering helpers kept out of the executor so its function count stays low. */
internal fun renderBook(book: Book): String {
    val tags = if (book.tags.isEmpty()) "-" else book.tags.sorted().joinToString(",")
    val rating = book.rating?.let { "$it/5" } ?: "-"
    return "${book.id}  [${book.status}]  ${book.title} — ${book.author}  tags=$tags  rating=$rating"
}

internal fun renderStats(stats: ReadingStats): String = buildString {
    appendLine("total: ${stats.total}")
    appendLine("unread: ${stats.unread}  reading: ${stats.reading}  read: ${stats.read}")
    val average = stats.averageRating?.let { String.format(Locale.ROOT, "%.2f", it) } ?: "n/a"
    appendLine("average rating: $average")
    append("tags: ")
    appendLine(
        if (stats.tagCounts.isEmpty()) "none"
        else stats.tagCounts.entries.sortedByDescending { it.value }
            .joinToString(", ") { "${it.key}(${it.value})" },
    )
}.trimEnd()
