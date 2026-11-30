package edu.njuist.sdtools.readinglist.cli

import edu.njuist.sdtools.readinglist.domain.BookId
import edu.njuist.sdtools.readinglist.domain.ReadingStatus

/** Parsed CLI commands. Parsing is total: invalid input never reaches the domain. */
sealed interface Command {
    data object Help : Command

    data class Add(
        val title: String,
        val author: String,
        val isbn: String?,
        val tags: List<String>,
    ) : Command

    data class ListBooks(
        val status: ReadingStatus?,
        val tag: String?,
        val sort: SortKey,
    ) : Command

    data class Start(val id: BookId) : Command

    data class Finish(val id: BookId, val rating: Int?) : Command

    data class Rate(val id: BookId, val rating: Int) : Command

    data class Tag(val id: BookId, val add: List<String>, val remove: List<String>) : Command

    data class Search(val keyword: String) : Command

    data object Stats : Command

    data class Remove(val id: BookId) : Command
}

enum class SortKey {
    TITLE,
    ADDED,
    RATING,
}
