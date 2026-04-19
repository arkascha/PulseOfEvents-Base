package org.rustygnome.pulse.base.core.plugin

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.file.Files
import java.nio.file.Path

class PulsePluginManagerTest {
    @TempDir
    lateinit var tempDir: Path

    @Test
    fun `installs pulse archive and exposes descriptor`() {
        val archive = ByteArrayOutputStream().also { output ->
            PulsePackageBuilder().buildArchive(sourceDirectory(), null, output)
        }

        val manager = PulsePluginManager(FileSystemPulseStorage(tempDir))
        val installed = manager.install(ByteArrayInputStream(archive.toByteArray()), preferredId = "sample")

        assertEquals("sample", installed.id)
        assertEquals("Sample Pulse", installed.descriptor.name)
        assertEquals("message-new-instant", installed.descriptor.eventSounds.single())
        assertTrue(Files.exists(tempDir.resolve("sample/mapping.js")))
    }

    private fun sourceDirectory(): Path {
        val source = tempDir.resolve("source")
        Files.createDirectories(source)
        Files.writeString(
            source.resolve("config.json"),
            """
            {
              "name": "Sample Pulse",
              "type": "WEBSOCKET",
              "description": "Sample",
              "webSocketUrl": "wss://example.test",
              "acousticStyle": "minimal-ui",
              "eventSounds": ["message-new-instant"]
            }
            """.trimIndent()
        )
        Files.writeString(source.resolve("mapping.js"), """({ sample: "message-new-instant" });""")
        return source
    }
}
