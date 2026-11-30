package edu.njuist.sdtools.readinglist.cli

import edu.njuist.sdtools.readinglist.domain.Book
import edu.njuist.sdtools.readinglist.domain.BookId
import edu.njuist.sdtools.readinglist.domain.ReadingList
import edu.njuist.sdtools.readinglist.domain.ValidationError
import edu.njuist.sdtools.readinglist.domain.stats
import edu.njuist.sdtools.readinglist.persistence.BookRepository
import java.time.Instant
import java.util.UUID

/** Applies parsed commands to the aggregate and persists after each mutation. */
class CommandExecutor(
    private val list: ReadingList,
    private val repository: BookRepository,
) {
    fun execute(command: Command): String = when (command) {
        Command.Help -> USAGE
        is Command.Add -> add(command)
        is Command.ListBooks -> listBooks(command)
        is Command.Start -> changeStatus(command.id) { it.start() }
        is Command.Finish -> changeStatus(command.id) { it.finish(command.rating) }
        is Command.Rate -> rate(command.id, command.rating)
        is Command.Tag -> tag(command)
        is Command.Search -> search(command.keyword)
        Command.Stats -> renderStats(list.stats())
        is Command.Remove -> remove(command.id)
    }

    private fun add(command: Command.Add): String {
        val book = Book(
            id = newId(),
            title = command.title,
            author = command.author,
            isbn = command.isbn?.takeIf { it.isNotBlank() },
            tags = Book.normalizeTags(command.tags),
            addedAt = Instant.now(),
        )
        list.add(book)
        save()
        return "added ${book.id}  ${book.title}"
    }

    private fun changeStatus(id: BookId, transform: (Book) -> Book): String {
        val updated = transform(list.require(id))
        list.update(updated)
        save()
        return "updated: ${updated.title}"
    }

    private fun rate(id: BookId, rating: Int): String {
        val updated = list.require(id).rate(rating)
        list.update(updated)
        save()
        return "rated ${updated.title}: $rating/5"
    }

    private fun tag(command: Command.Tag): String {
        if (command.add.isEmpty() && command.remove.isEmpty()) {
            throw ValidationError("tag requires at least one of --add or --remove")
        }
        val current = list.require(command.id)
        val combined = current.tags + Book.normalizeTags(command.add)
        list.update(current.copy(tags = combined - Book.normalizeTags(command.remove)))
        save()
        return "tags updated"
    }

    private fun remove(id: BookId): String {
        val removed = list.remove(id)
        save()
        return "removed: ${removed.title}"
    }

    private fun listBooks(command: Command.ListBooks): String {
        val books = when {
            command.tag != null -> list.byTag(command.tag)
            command.status != null -> list.byStatus(command.status)
            else -> list.all()
        }
        val sorted = when (command.sort) {
            SortKey.TITLE -> books.sortedBy { it.title.lowercase() }
            SortKey.ADDED -> books.sortedBy { it.addedAt }
            SortKey.RATING -> list.ranked().filter { candidate -> books.any { it.id == candidate.id } }
        }
        if (sorted.isEmpty()) return "no books found"
        return sorted.joinToString("\n") { renderBook(it) }
    }

    private fun search(keyword: String): String {
        val needle = keyword.trim().lowercase()
        if (needle.isEmpty()) throw ValidationError("search keyword must not be blank")
        val matches = list.all().filter {
            it.title.lowercase().contains(needle) ||
                it.author.lowercase().contains(needle) ||
                it.tags.any { tag -> tag.contains(needle) }
        }
        if (matches.isEmpty()) return "no matches for '$keyword'"
        return matches.joinToString("\n") { renderBook(it) }
    }

    private fun save() = repository.save(list.all())

    private fun newId(): BookId = BookId(UUID.randomUUID().toString().take(ID_LENGTH))

    companion object {
        private const val ID_LENGTH = 8
        private val USAGE = """
            |Usage:
            |  add <title> --author <author> [--isbn <isbn>] [--tags t1,t2]
            |  list [--status UNREAD|READING|READ] [--tag <tag>] [--sort title|added|rating]
            |  start <id> | finish <id> [--rating 1-5] | rate <id> --rating 1-5
            |  tag <id> [--add t1,t2] [--remove t1,t2]
            |  search <keyword> | stats | remove <id> | help
        """.trimMargin()
    }
}
