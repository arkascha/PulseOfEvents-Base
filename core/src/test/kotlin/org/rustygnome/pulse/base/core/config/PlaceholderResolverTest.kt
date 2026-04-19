package org.rustygnome.pulse.base.core.config

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PlaceholderResolverTest {
    private val resolver = PlaceholderResolver()

    @Test
    fun `extracts placeholders from template`() {
        assertEquals(setOf("API_KEY", "SECRET"), resolver.placeholders("a=\${API_KEY},b=\${SECRET}"))
    }

    @Test
    fun `resolves known placeholders and leaves unknown values`() {
        val resolved = resolver.resolve(
            """{"apiKey":"${'$'}{API_KEY}","other":"${'$'}{MISSING}"}""",
            mapOf("API_KEY" to "abc123")
        )

        assertTrue(resolved.contains("abc123"))
        assertTrue(resolved.contains("\${MISSING}"))
    }
}
