package io.justtrack.kmp

import io.justtrack.kmp.config.Assignment
import io.justtrack.kmp.config.JusttrackRemoteConfigSettings
import kotlinx.coroutines.Deferred
import io.justtrack.config.Assignment as NativeAssignment
import io.justtrack.config.JusttrackRemoteConfigSettings as NativeRemoteConfigSettings
import io.justtrack.config.RemoteConfig as NativeRemoteConfig

internal class NativeRemoteConfigBridgeImpl(private val remoteConfig: NativeRemoteConfig) : NativeRemoteConfigBridge {
    override fun fetch(): Deferred<*> = remoteConfig.fetch().asDeferred()

    override fun activate(experiments: List<String>): Deferred<*> = remoteConfig.activate(experiments).asDeferred()

    override fun fetchAndActivate(): Deferred<*> = remoteConfig.fetchAndActivate().asDeferred()

    override fun setConfig(settings: JusttrackRemoteConfigSettings) {
        remoteConfig.setConfig(NativeRemoteConfigSettings(settings.minimumFetchIntervalInSeconds))
    }

    // Null before the first fetch.
    override fun getAll(): List<Assignment> = remoteConfig.getAll().orEmpty().map { it.toAssignment() }

    override fun getBoolean(configKey: String): Boolean? = remoteConfig.getBoolean(configKey)

    override fun getDouble(configKey: String): Double? = remoteConfig.getDouble(configKey)

    override fun getInt(configKey: String): Int? = remoteConfig.getInt(configKey)

    override fun getLong(configKey: String): Long? = remoteConfig.getLong(configKey)

    override fun getString(configKey: String): String? = remoteConfig.getString(configKey)
}

private fun NativeAssignment.toAssignment() = Assignment(configKey, configValue, experimentId, isPending)
