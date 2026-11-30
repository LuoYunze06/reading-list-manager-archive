package edu.njuist.sdtools.readinglist.cli

import edu.njuist.sdtools.readinglist.domain.BookId
import edu.njuist.sdtools.readinglist.domain.ReadingStatus
import edu.njuist.sdtools.readinglist.domain.ValidationError

/**
 * Hand-written parser for the small command grammar. No reflection or external
 * CLI library, so argument handling is explicit and fully testable.
 *
 * Grammar:
 *   add <title> --author <a> [--isbn <i>] [--tags t1,t2]
 *   list [--status UNREAD|READING|READ] [--tag t] [--sort title|added|rating]
 *   start <id> | finish <id> [--rating 1-5] | rate <id> --rating 1-5
 *   tag <id> [--add t1,t2] [--remove t1,t2]
 *   search <keyword> | stats | remove <id>
 */
class CommandParser {

    fun parse(args: Array<String>): Command {
        if (args.isEmpty()) return Command.Help
        return when (args[0]) {
            "help", "--help", "-h" -> Command.Help
            "add" -> parseAdd(args)
            "list" -> parseList(args)
            "start" -> Command.Start(parseId(requireValue(args, 1, "start <id>")))
            "finish" -> parseFinish(args)
            "rate" -> parseRate(args)
            "tag" -> parseTag(args)
            "search" -> Command.Search(requireValue(args, 1, "search <keyword>"))
            "stats" -> Command.Stats
            "remove" -> Command.Remove(parseId(requireValue(args, 1, "remove <id>")))
            else -> throw ValidationError("unknown command '${args[0]}'; run 'help' for usage")
        }
    }

    private fun parseAdd(args: Array<String>): Command {
        val title = requireValue(args, 1, "add <title> --author <author>")
        val options = Options(args.drop(2))
        return Command.Add(
            title = title,
            author = options.single("--author") ?: throw ValidationError("add requires --author <author>"),
            isbn = options.single("--isbn"),
            tags = options.single("--tags")?.let { splitTags(it) }.orEmpty(),
        )
    }

    private fun parseList(args: Array<String>): Command {
        val options = Options(args.drop(1))
        val status = options.single("--status")?.let { parseStatus(it) }
        val sort = options.single("--sort")?.let { parseSort(it) } ?: SortKey.ADDED
        return Command.ListBooks(status, options.single("--tag"), sort)
    }

    private fun parseFinish(args: Array<String>): Command {
        val options = Options(args.drop(2))
        val rating = options.single("--rating")?.let { parseRating(it) }
        return Command.Finish(parseId(requireValue(args, 1, "finish <id>")), rating)
    }

    private fun parseRate(args: Array<String>): Command {
        val options = Options(args.drop(2))
        val rating = options.single("--rating")?.let { parseRating(it) }
            ?: throw ValidationError("rate requires --rating <1-5>")
        return Command.Rate(parseId(requireValue(args, 1, "rate <id> --rating <1-5>")), rating)
    }

    private fun parseTag(args: Array<String>): Command {
        val options = Options(args.drop(2))
        return Command.Tag(
            id = parseId(requireValue(args, 1, "tag <id> [--add tags] [--remove tags]")),
            add = options.single("--add")?.let { splitTags(it) }.orEmpty(),
            remove = options.single("--remove")?.let { splitTags(it) }.orEmpty(),
        )
    }
}

private fun requireValue(args: Array<String>, index: Int, usage: String): String =
    args.getOrNull(index)?.takeIf { !it.startsWith("--") }
        ?: throw ValidationError("missing argument; usage: $usage")

private fun parseId(value: String): BookId =
    BookId(value.takeIf { it.isNotBlank() } ?: throw ValidationError("id must not be blank"))

private fun parseStatus(value: String): ReadingStatus =
    runCatching { ReadingStatus.valueOf(value.uppercase()) }
        .getOrElse { throw ValidationError("invalid status '$value'; use UNREAD, READING or READ") }

private fun parseRating(value: String): Int {
    val rating = value.toIntOrNull() ?: throw ValidationError("rating must be a number 1-5, got '$value'")
    if (rating !in MIN_RATING..MAX_RATING) throw ValidationError("rating must be 1-5, got $rating")
    return rating
}

private fun parseSort(value: String): SortKey =
    runCatching { SortKey.valueOf(value.uppercase()) }
        .getOrElse { throw ValidationError("invalid sort '$value'; use title, added or rating") }

private fun splitTags(value: String): List<String> = value.split(',').map { it.trim() }

private const val MIN_RATING = 1
private const val MAX_RATING = 5

/** Minimal option table: each flag accepts exactly one value. */
private class Options(tokens: List<String>) {
    private val values = HashMap<String, String>()

    init {
        var index = 0
        while (index < tokens.size) {
            val key = tokens[index]
            if (!key.startsWith("--")) throw ValidationError("unexpected argument '$key'")
            val value = tokens.getOrNull(index + 1)
                ?: throw ValidationError("option '$key' requires a value")
            if (value.startsWith("--")) throw ValidationError("option '$key' requires a value")
            if (values.put(key, value) != null) throw ValidationError("duplicate option '$key'")
            index += 2
        }
    }

    fun single(key: String): String? = values[key]
}
