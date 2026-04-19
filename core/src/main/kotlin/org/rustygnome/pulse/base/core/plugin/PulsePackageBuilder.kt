package org.rustygnome.pulse.base.core.plugin

import org.rustygnome.pulse.base.core.config.PulseConfigParser
import org.rustygnome.pulse.base.core.model.PulseAssetIndexEntry
import java.io.OutputStream
import java.nio.file.Files
import java.nio.file.Path
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.io.path.isDirectory
import kotlin.io.path.name
import kotlin.streams.toList

class PulsePackageBuilder(
    private val configParser: PulseConfigParser = PulseConfigParser()
) {
    fun buildArchive(sourceDirectory: Path, soundsRoot: Path?, outputStream: OutputStream) {
        require(sourceDirectory.isDirectory()) { "Source directory does not exist: $sourceDirectory" }

        ZipOutputStream(outputStream).use { zip ->
            Files.walk(sourceDirectory).use { stream ->
                stream.filter { !Files.isDirectory(it) }.forEach { file ->
                    val relativePath = sourceDirectory.relativize(file).toString().replace('\\', '/')
                    zip.putNextEntry(ZipEntry(relativePath))
                    Files.copy(file, zip)
                    zip.closeEntry()
                }
            }

            val configFile = sourceDirectory.resolve("config.json")
            if (soundsRoot != null && Files.exists(configFile)) {
                val descriptor = configParser.parse(Files.readString(configFile))
                val acousticStyle = descriptor.acousticStyle
                if (!acousticStyle.isNullOrBlank()) {
                    val soundsDirectory = soundsRoot.resolve(acousticStyle)
                    if (Files.isDirectory(soundsDirectory)) {
                        Files.walk(soundsDirectory).use { stream ->
                            stream.filter { !Files.isDirectory(it) }.forEach { file ->
                                val relativePath = "sounds/${soundsDirectory.relativize(file).toString().replace('\\', '/')}"
                                zip.putNextEntry(ZipEntry(relativePath))
                                Files.copy(file, zip)
                                zip.closeEntry()
                            }
                        }
                    }
                }
            }
        }
    }

    fun buildIndex(sourceRoot: Path): List<PulseAssetIndexEntry> {
        if (!Files.isDirectory(sourceRoot)) {
            return emptyList()
        }

        return Files.list(sourceRoot).use { stream ->
            stream.filter(Files::isDirectory).sorted().map { directory ->
                val configFile = directory.resolve("config.json")
                val descriptor = configParser.parse(Files.readString(configFile))
                PulseAssetIndexEntry(
                    filename = "${directory.name}.pulse",
                    name = descriptor.name,
                    description = descriptor.description
                )
            }.toList()
        }
    }
}
