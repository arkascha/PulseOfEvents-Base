package org.rustygnome.pulse.base.core.model

data class PulsePluginDescriptor(
    val name: String,
    val type: PulseType,
    val description: String = "",
    val bootstrapServers: String? = null,
    val topic: String? = null,
    val apiKey: String? = null,
    val apiSecret: String? = null,
    val proxyUrl: String? = null,
    val webSocketUrl: String? = null,
    val webSocketPayload: String? = null,
    val eventFile: String? = null,
    val eventSounds: List<String> = emptyList(),
    val acousticStyle: String? = null,
    val timestampProperty: String? = null,
    val rawConfig: String
)
