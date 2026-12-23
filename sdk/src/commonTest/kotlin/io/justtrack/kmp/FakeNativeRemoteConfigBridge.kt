package io.justtrack.kmp

import io.justtrack.kmp.config.Assignment
import io.justtrack.kmp.config.JusttrackRemoteConfigSettings
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Deferred

internal class FakeNativeRemoteConfigBridge : NativeRemoteConfigBridge {
    /** The calls in order, with their arguments. */
    val calls = mutableListOf<String>()

    /** What [fetch], [activate] and [fetchAndActivate] return. */
    var result: Deferred<*> = CompletableDeferred(Unit)

    var settings: JusttrackRemoteConfigSettings? = null
        private set

    /** What [getAll] returns. */
    val assignments = listOf(Assignment("key", "42", "experiment-id", isPending = true))

    override fun fetch(): Deferred<*> {
        calls += "fetch()"
        return result
    }

    override fun activate(experiments: List<String>): Deferred<*> {
        calls += "activate($experiments)"
        return result
    }

    override fun fetchAndActivate(): Deferred<*> {
        calls += "fetchAndActivate()"
        return result
    }

    override fun setConfig(settings: JusttrackRemoteConfigSettings) {
        this.settings = settings
    }

    override fun getAll(): List<Assignment> = assignments

    override fun getBoolean(configKey: String): Boolean? = true.takeIf { configKey == "key" }

    override fun getDouble(configKey: String): Double? = 42.5.takeIf { configKey == "key" }

    override fun getInt(configKey: String): Int? = 42.takeIf { configKey == "key" }

    override fun getLong(configKey: String): Long? = 4_200_000_000L.takeIf { configKey == "key" }

    override fun getString(configKey: String): String? = "42".takeIf { configKey == "key" }
}
