package io.justtrack.kmp

import io.justtrack.kmp.config.Assignment
import io.justtrack.kmp.config.JusttrackRemoteConfigSettings
import io.justtrack.kmp.internal.shim.JTKAssignment
import io.justtrack.kmp.internal.shim.JTKSdk
import kotlinx.coroutines.Deferred

internal class NativeRemoteConfigBridgeImpl(private val sdk: JTKSdk) : NativeRemoteConfigBridge {
    override fun fetch(): Deferred<*> = deferredVoid(sdk::fetchRemoteConfigWithCompletion)

    override fun activate(experiments: List<String>): Deferred<*> = deferredVoid { completion ->
        sdk.activateRemoteConfigWithExperimentIds(experiments, completion)
    }

    override fun fetchAndActivate(): Deferred<*> = deferredVoid(sdk::fetchAndActivateRemoteConfigWithCompletion)

    override fun setConfig(settings: JusttrackRemoteConfigSettings) {
        sdk.setRemoteConfigWithMinimumFetchIntervalInSeconds(settings.minimumFetchIntervalInSeconds)
    }

    override fun getAll(): List<Assignment> = sdk.remoteConfigAssignments().filterIsInstance<JTKAssignment>().map { it.toAssignment() }

    override fun getBoolean(configKey: String): Boolean? = sdk.remoteConfigBoolWithConfigKey(configKey)?.boolValue

    override fun getDouble(configKey: String): Double? = sdk.remoteConfigDoubleWithConfigKey(configKey)?.doubleValue

    override fun getInt(configKey: String): Int? = getLong(configKey)?.toIntOrNull()

    override fun getLong(configKey: String): Long? = sdk.remoteConfigIntWithConfigKey(configKey)?.longLongValue

    override fun getString(configKey: String): String? = sdk.remoteConfigStringWithConfigKey(configKey)
}

private fun JTKAssignment.toAssignment() = Assignment(configKey(), configValue(), experimentId(), isPending())

// The iOS SDK only has a 64-bit getter: a value outside Int's range is null here.
internal fun Long.toIntOrNull(): Int? = toInt().takeIf { it.toLong() == this }
