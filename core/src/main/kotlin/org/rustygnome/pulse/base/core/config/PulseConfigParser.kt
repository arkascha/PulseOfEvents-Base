package org.rustygnome.pulse.base.core.config

import com.fasterxml.jackson.databind.DeserializationFeature
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.KotlinModule
import com.fasterxml.jackson.module.kotlin.readValue
import org.rustygnome.pulse.base.core.model.PulsePluginDescriptor
import org.rustygnome.pulse.base.core.model.PulseType

class PulseConfigParser(
    private val objectMapper: ObjectMapper = defaultObjectMapper()
) {
    fun parse(configContent: String): PulsePluginDescriptor {
        val node = objectMapper.readTree(configContent)
        return PulsePluginDescriptor(
            name = node.path("name").asText("Unnamed Pulse"),
            type = PulseType.from(node.path("type").asText(null)),
            description = node.path("description").asText(""),
            bootstrapServers = node.path("bootstrapServers").textValue(),
            topic = node.path("topic").textValue(),
            apiKey = node.path("apiKey").textValue(),
            apiSecret = node.path("apiSecret").textValue(),
            proxyUrl = node.path("proxyUrl").textValue(),
            webSocketUrl = node.path("webSocketUrl").textValue(),
            webSocketPayload = node.path("webSocketPayload").textValue(),
            eventFile = node.path("eventFile").textValue(),
            eventSounds = node.path("eventSounds")
                .takeIf { it.isArray }
                ?.let { objectMapper.readValue<List<String>>(it.traverse()) }
                .orEmpty(),
            acousticStyle = node.path("acousticStyle").textValue(),
            timestampProperty = node.path("timestampProperty").textValue(),
            rawConfig = configContent
        )
    }

    companion object {
        fun defaultObjectMapper(): ObjectMapper = ObjectMapper()
            .registerModule(KotlinModule.Builder().build())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
    }
}
