package org.rustygnome.pulse.base.core.model

import java.nio.file.Path

data class InstalledPulsePlugin(
    val id: String,
    val rootPath: Path,
    val mappingScript: String,
    val descriptor: PulsePluginDescriptor
)
