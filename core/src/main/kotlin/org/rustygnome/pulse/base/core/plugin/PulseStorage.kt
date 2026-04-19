package org.rustygnome.pulse.base.core.plugin

import java.io.InputStream
import java.nio.file.Path

interface PulseStorage {
    val root: Path

    fun createPluginDirectory(preferredId: String? = null): Path

    fun open(path: Path): InputStream

    fun delete(pluginId: String)

    fun listPluginDirectories(): List<Path>
}
