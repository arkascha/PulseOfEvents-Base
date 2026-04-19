package org.rustygnome.pulse.base.core.plugin

import java.io.InputStream
import java.nio.file.Files
import java.nio.file.Path
import java.time.Instant
import kotlin.streams.toList

class FileSystemPulseStorage(
    override val root: Path
) : PulseStorage {
    init {
        Files.createDirectories(root)
    }

    override fun createPluginDirectory(preferredId: String?): Path {
        val id = preferredId?.takeIf { it.isNotBlank() } ?: Instant.now().toEpochMilli().toString()
        val path = root.resolve(id)
        Files.createDirectories(path)
        return path
    }

    override fun open(path: Path): InputStream = Files.newInputStream(path)

    override fun delete(pluginId: String) {
        val target = root.resolve(pluginId)
        if (!Files.exists(target)) {
            return
        }
        Files.walk(target)
            .sorted(Comparator.reverseOrder())
            .forEach(Files::deleteIfExists)
    }

    override fun listPluginDirectories(): List<Path> =
        Files.list(root).use { stream -> stream.filter(Files::isDirectory).sorted().toList() }
}
