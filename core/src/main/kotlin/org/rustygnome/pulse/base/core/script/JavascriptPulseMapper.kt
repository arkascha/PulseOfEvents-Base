package org.rustygnome.pulse.base.core.script

import org.mozilla.javascript.Context
import org.mozilla.javascript.Scriptable
import org.mozilla.javascript.ScriptableObject
import org.rustygnome.pulse.base.core.model.PlaybackInstruction

class JavascriptPulseMapper(
    private val script: String
) {
    private val scope: Scriptable = Context.enter().useRhino { initStandardObjects() }

    fun evaluate(eventJson: String): PlaybackInstruction {
        val result = Context.enter().useRhino {
            val eventObject = evaluateString(scope, "($eventJson)", "event-json", 1, null)
            scope.put("event", scope, eventObject)
            evaluateString(scope, script, "pulse-script", 1, null)
        }

        if (result !is ScriptableObject) {
            return PlaybackInstruction()
        }

        return PlaybackInstruction(
            sample = result.getValue("sample")?.toString(),
            pitch = result.getNumericValue("pitch", 1.0),
            volume = result.getNumericValue("volume", 1.0),
            duration = result.getNumericValue("duration", 0.0).toLong()
        )
    }

    private fun ScriptableObject.getValue(key: String): Any? =
        get(key, this).takeUnless { it == Scriptable.NOT_FOUND }

    private fun ScriptableObject.getNumericValue(key: String, fallback: Double): Double =
        try {
            getValue(key)?.let(Context::toNumber) ?: fallback
        } catch (_: Exception) {
            fallback
        }

    private inline fun <T> Context.useRhino(block: Context.() -> T): T =
        try {
            optimizationLevel = -1
            block()
        } finally {
            Context.exit()
        }
}
