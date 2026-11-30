package edu.njuist.sdtools.readinglist.persistence

import edu.njuist.sdtools.readinglist.domain.PersistenceError
import edu.njuist.sdtools.readinglist.domain.ValidationError
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path

class PersistenceErrorTest {

    @TempDir
    lateinit var temp: Path

    @Test
    fun `malformed JSON is reported as a persistence error`() {
        val file = temp.resolve("bad.json")
        Files.writeString(file, "not json at all")
        assertThrows(PersistenceError::class.java) { JsonFileRepository(file).load() }
    }

    @Test
    fun `invalid timestamp is reported as a validation error`() {
        val file = temp.resolve("bad-time.json")
        Files.writeString(file, """[{"id":"a","title":"T","author":"A","status":"UNREAD","addedAt":"yesterday"}]""")
        assertThrows(ValidationError::class.java) { JsonFileRepository(file).load() }
    }

    @Test
    fun `unknown fields in stored data are rejected`() {
        val file = temp.resolve("extra.json")
        val json = """[{"id":"a","title":"T","author":"A","status":"UNREAD",""" +
            """"addedAt":"2026-01-01T00:00:00Z","futureField":123}]"""
        Files.writeString(file, json)
        assertThrows(PersistenceError::class.java) { JsonFileRepository(file).load() }
    }

    @Test
    fun `saving to a path that is a directory is a persistence error`() {
        val dir = Files.createDirectory(temp.resolve("asdir"))
        assertThrows(PersistenceError::class.java) { JsonFileRepository(dir).save(emptyList()) }
    }
}
