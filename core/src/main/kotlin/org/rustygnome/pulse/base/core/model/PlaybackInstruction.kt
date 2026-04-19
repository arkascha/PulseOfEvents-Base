package org.rustygnome.pulse.base.core.model

data class PlaybackInstruction(
    val sample: String? = null,
    val pitch: Double = 1.0,
    val volume: Double = 1.0,
    val duration: Long = 0L
)
