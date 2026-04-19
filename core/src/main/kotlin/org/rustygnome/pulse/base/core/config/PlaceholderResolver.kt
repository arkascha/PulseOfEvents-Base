package org.rustygnome.pulse.base.core.config

class PlaceholderResolver {
    private val pattern = Regex("\\$\\{([^}]+)}")

    fun placeholders(text: String): Set<String> = pattern.findAll(text).map { it.groupValues[1] }.toSet()

    fun resolve(text: String, values: Map<String, String>): String {
        var resolved = text
        placeholders(text).forEach { placeholder ->
            val value = values[placeholder] ?: return@forEach
            resolved = resolved.replace("\${$placeholder}", value)
        }
        return resolved
    }
}
