package edu.njuist.sdtools.readinglist.persistence

import edu.njuist.sdtools.readinglist.domain.Book
import edu.njuist.sdtools.readinglist.domain.PersistenceError
import edu.njuist.sdtools.readinglist.domain.ReadingListException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

/**
 * JSON-file repository with atomic writes.
 *
 * Save writes to a sibling temporary file, then moves it into place. This prevents a
 * crash mid-write from leaving a truncated data file. The temporary file is removed
 * on failure. All storage errors are converted to [PersistenceError] so the CLI can
 * report them without leaking stack traces.
 */
class JsonFileRepository(
    val path: Path,
    private val json: Json = DEFAULT_JSON,
) : BookRepository {

    override fun load(): List<Book> {
        if (!Files.exists(path)) return emptyList()
        return try {
            val text = Files.readString(path, StandardCharsets.UTF_8)
            json.decodeFromString<List<BookRecord>>(text).map { it.toBook() }
        } catch (e: SerializationException) {
            throw PersistenceError(path.toString(), e)
        } catch (e: ReadingListException) {
            throw e
        } catch (e: IOException) {
            throw PersistenceError(path.toString(), e)
        }
    }

    override fun save(books: Collection<Book>) {
        val temp = path.resolveSibling("${path.fileName}.tmp")
        try {
            path.parent?.let { Files.createDirectories(it) }
            Files.writeString(temp, json.encodeToString(books.map { it.toRecord() }), StandardCharsets.UTF_8)
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
        } catch (e: IOException) {
            throw PersistenceError(path.toString(), e)
        } finally {
            Files.deleteIfExists(temp)
        }
    }

    companion object {
        private val DEFAULT_JSON = Json { prettyPrint = true }
    }
}
