package org.rustygnome.pulse.base.core.plugin

import org.rustygnome.pulse.base.core.config.PulseConfigParser
import org.rustygnome.pulse.base.core.model.InstalledPulsePlugin
import java.io.InputStream
import java.nio.file.Files
import java.nio.file.Path
import java.util.UUID
import java.util.zip.ZipInputStream
import kotlin.io.path.absolutePathString
import kotlin.io.path.name

class PulsePluginManager(
    private val storage: PulseStorage,
    private val configParser: PulseConfigParser = PulseConfigParser()
) {
    fun install(archive: InputStream, preferredId: String? = null): InstalledPulsePlugin {
        val targetDir = storage.createPluginDirectory(preferredId ?: UUID.randomUUID().toString())

        try {
            unpackArchive(archive, targetDir)
            val mappingScript = Files.readString(targetDir.resolve("mapping.js"))
            val configContent = Files.readString(targetDir.resolve("config.json"))
            return InstalledPulsePlugin(
                id = targetDir.name,
                rootPath = targetDir,
                mappingScript = mappingScript,
                descriptor = configParser.parse(configContent)
            )
        } catch (ex: Exception) {
            storage.delete(targetDir.name)
            throw ex
        }
    }

    fun load(pluginId: String): InstalledPulsePlugin {
        val root = storage.root.resolve(pluginId)
        return InstalledPulsePlugin(
            id = pluginId,
            rootPath = root,
            mappingScript = Files.readString(root.resolve("mapping.js")),
            descriptor = configParser.parse(Files.readString(root.resolve("config.json")))
        )
    }

    fun listInstalled(): List<InstalledPulsePlugin> = storage.listPluginDirectories().map { load(it.name) }

    fun delete(pluginId: String) {
        storage.delete(pluginId)
    }

    private fun unpackArchive(archive: InputStream, targetDir: Path) {
        var hasMapping = false
        var hasConfig = false

        ZipInputStream(archive).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                val entryPath = targetDir.resolve(entry.name).normalize()
                require(entryPath.startsWith(targetDir)) { "Illegal archive entry: ${entry.name}" }

                if (entry.isDirectory) {
                    Files.createDirectories(entryPath)
                } else {
                    Files.createDirectories(entryPath.parent)
                    Files.newOutputStream(entryPath).use { output -> zip.copyTo(output) }
                    hasMapping = hasMapping || entry.name == "mapping.js"
                    hasConfig = hasConfig || entry.name == "config.json"
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }

        require(hasMapping) { "Pulse archive ${targetDir.absolutePathString()} does not contain mapping.js" }
        require(hasConfig) { "Pulse archive ${targetDir.absolutePathString()} does not contain config.json" }
    }
}
