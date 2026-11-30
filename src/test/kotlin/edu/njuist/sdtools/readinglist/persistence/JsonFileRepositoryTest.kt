package edu.njuist.sdtools.readinglist.persistence

import edu.njuist.sdtools.readinglist.domain.Book
import edu.njuist.sdtools.readinglist.domain.BookId
import edu.njuist.sdtools.readinglist.domain.ReadingStatus
import edu.njuist.sdtools.readinglist.domain.ValidationError
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path
import java.time.Instant

class JsonFileRepositoryTest {

    @TempDir
    lateinit var temp: Path

    private fun book(id: String = "a1") = Book(
        id = BookId(id),
        title = "Title",
        author = "Author",
        isbn = "978-0",
        tags = setOf("kotlin", "fp"),
        status = ReadingStatus.READ,
        rating = 5,
        addedAt = Instant.parse("2026-01-01T00:00:00Z"),
        finishedAt = Instant.parse("2026-01-02T00:00:00Z"),
    )

    @Test
    fun `round trip preserves all fields`() {
        val repository = JsonFileRepository(temp.resolve("nested/books.json"))
        repository.save(listOf(book()))

        val loaded = repository.load()
        assertEquals(1, loaded.size)
        assertEquals(book(), loaded.single())
        assertTrue(Files.exists(temp.resolve("nested/books.json")))
    }

    @Test
    fun `missing file loads as empty list`() {
        assertTrue(JsonFileRepository(temp.resolve("absent.json")).load().isEmpty())
    }

    @Test
    fun `save leaves no temporary file`() {
        val repository = JsonFileRepository(temp.resolve("books.json"))
        repository.save(listOf(book()))
        val leftovers = Files.list(temp).use { stream ->
            stream.filter { it.fileName.toString().endsWith(".tmp") }.count()
        }
        assertEquals(0, leftovers)
    }

    @Test
    fun `corrupt status is reported as validation error`() {
        val file = temp.resolve("books.json")
        Files.writeString(
            file,
            """[{"id":"a1","title":"T","author":"A","status":"ARCHIVED","addedAt":"2026-01-01T00:00:00Z"}]""",
        )
        assertThrows(ValidationError::class.java) { JsonFileRepository(file).load() }
    }
}
