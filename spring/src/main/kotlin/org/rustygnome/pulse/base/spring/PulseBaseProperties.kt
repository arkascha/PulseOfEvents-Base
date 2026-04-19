package org.rustygnome.pulse.base.spring

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "pulse.base")
data class PulseBaseProperties(
    var storageRoot: String = "build/pulse-base/plugins",
    var github: GitHub = GitHub()
) {
    data class GitHub(
        var owner: String = "arkascha",
        var repository: String = "PulseOfEvents",
        var userAgent: String = "PulseBase"
    )
}
