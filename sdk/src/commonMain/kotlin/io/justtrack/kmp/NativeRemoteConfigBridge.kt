package io.justtrack.kmp

import io.justtrack.kmp.config.Assignment
import io.justtrack.kmp.config.JusttrackRemoteConfigSettings
import kotlinx.coroutines.Deferred

/** The native SDK's remote config. */
internal interface NativeRemoteConfigBridge {
    fun fetch(): Deferred<*>

    fun activate(experiments: List<String>): Deferred<*>

    fun fetchAndActivate(): Deferred<*>

    fun setConfig(settings: JusttrackRemoteConfigSettings)

    fun getAll(): List<Assignment>

    fun getBoolean(configKey: String): Boolean?

    fun getDouble(configKey: String): Double?

    fun getInt(configKey: String): Int?

    fun getLong(configKey: String): Long?

    fun getString(configKey: String): String?
}
