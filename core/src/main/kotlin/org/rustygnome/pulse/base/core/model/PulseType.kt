package org.rustygnome.pulse.base.core.model

enum class PulseType {
    KAFKA,
    FILE,
    WEBSOCKET,
    RANDOM,
    RHYTHMIC,
    UNKNOWN;

    companion object {
        fun from(raw: String?): PulseType = entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: UNKNOWN
    }
}
