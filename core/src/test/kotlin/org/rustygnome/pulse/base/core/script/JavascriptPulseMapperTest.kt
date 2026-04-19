package org.rustygnome.pulse.base.core.script

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class JavascriptPulseMapperTest {
    @Test
    fun `maps event json into playback instruction`() {
        val mapper = JavascriptPulseMapper(
            """
            var result = { sample: "fallback", pitch: 1.0, volume: 0.2 };
            if (event.type === "ORDER_CREATED") {
              result.sample = "outcome-success";
              result.volume = Math.min(event.amount / 500, 1.0);
            }
            result;
            """.trimIndent()
        )

        val instruction = mapper.evaluate("""{"type":"ORDER_CREATED","amount":250}""")

        assertEquals("outcome-success", instruction.sample)
        assertEquals(0.5, instruction.volume)
        assertEquals(1.0, instruction.pitch)
    }
}
