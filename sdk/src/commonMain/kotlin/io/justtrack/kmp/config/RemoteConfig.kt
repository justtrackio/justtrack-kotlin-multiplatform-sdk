package io.justtrack.kmp.config

import io.justtrack.kmp.JustTrackSdk
import io.justtrack.kmp.NativeRemoteConfigBridge
import io.justtrack.kmp.exceptions.JustTrackException
import io.justtrack.kmp.exceptions.SdkNotTrackingException
import kotlin.coroutines.cancellation.CancellationException

/**
 * The remote config of A/B tests: [fetch] gets the user's [Assignment]s from the justtrack server, [activate] tells the
 * server that the app uses them, and the getters read their values.
 *
 * The SDK keeps the fetched assignments on the device, so the getters also return them after the app restarts and while
 * the SDK isn't running. Get it from [JustTrackSdk.remoteConfig]. Before [JustTrackSdk.initialize], the suspend calls
 * fail, the getters return null or an empty list and [setConfig] does nothing.
 *
 * The calls work on any thread. On iOS, make no other remote config call while a [fetch], [activate] or
 * [fetchAndActivate] runs: the SDK doesn't synchronize them.
 */
public class RemoteConfig internal constructor() {
    /**
     * Gets the user's assignments from the justtrack server and stores them instead of the earlier ones. Within the minimum
     * fetch interval after a fetch (see [setConfig]), it keeps the stored assignments and sends no request. The server can
     * shorten the interval. On iOS, it always sends a request while no assignments are stored, and a successful [activate]
     * restarts the interval.
     *
     * Cancelling the call only stops the waiting, not the request.
     *
     * @throws SdkNotTrackingException before [JustTrackSdk.initialize] and while the SDK isn't running.
     * @throws JustTrackException when the request failed, for example while the device is offline. The SDK can first try
     * again up to three times, which can take minutes.
     */
    @Throws(JustTrackException::class, CancellationException::class)
    public suspend fun fetch() {
        requireBridge().fetch().await()
    }

    /**
     * Tells the justtrack server that the app uses the assignments of [experiments], the [Assignment.experimentId]s of
     * [getAll]. Skips experiments whose assignments aren't pending and sends no request if none is left.
     *
     * Cancelling the call only stops the waiting, not the request.
     *
     * @throws SdkNotTrackingException before [JustTrackSdk.initialize] and while the SDK isn't running.
     * @throws JustTrackException when the request failed. The SDK can first try again up to three times, which can take
     * minutes.
     */
    @Throws(JustTrackException::class, CancellationException::class)
    public suspend fun activate(experiments: List<String>) {
        requireBridge().activate(experiments).await()
    }

    /**
     * Calls [fetch], then [activate] with the experiments of all assignments.
     *
     * Cancelling the call only stops the waiting, not the requests.
     *
     * @throws SdkNotTrackingException before [JustTrackSdk.initialize] and while the SDK isn't running.
     * @throws JustTrackException when a request failed, after the same retries as in [fetch] and [activate].
     */
    @Throws(JustTrackException::class, CancellationException::class)
    public suspend fun fetchAndActivate() {
        requireBridge().fetchAndActivate().await()
    }

    /**
     * Applies [settings] to the next [fetch] calls. On Android, the SDK keeps them across app restarts, on iOS until the app
     * closes.
     */
    public fun setConfig(settings: JusttrackRemoteConfigSettings) {
        bridge?.setConfig(settings)
    }

    /** Returns the stored assignments, pending or not. Empty before the first [fetch]. */
    public fun getAll(): List<Assignment> = bridge?.getAll().orEmpty()

    /**
     * Returns the value of the assignment with [configKey] as a Boolean: true for "true" and false for "false", ignoring case.
     * On Android, also with spaces around it. Null when there's no such assignment or the value is something else.
     */
    public fun getBoolean(configKey: String): Boolean? = bridge?.getBoolean(configKey)

    /** Returns the value of the assignment with [configKey] as a Double. Null when there's no such assignment or the value isn't a number. */
    public fun getDouble(configKey: String): Double? = bridge?.getDouble(configKey)

    /**
     * Returns the value of the assignment with [configKey] as an Int. Null when there's no such assignment or the value isn't
     * a whole number between [Int.MIN_VALUE] and [Int.MAX_VALUE].
     */
    public fun getInt(configKey: String): Int? = bridge?.getInt(configKey)

    /**
     * Returns the value of the assignment with [configKey] as a Long. Null when there's no such assignment or the value isn't
     * a whole number between [Long.MIN_VALUE] and [Long.MAX_VALUE].
     */
    public fun getLong(configKey: String): Long? = bridge?.getLong(configKey)

    /** Returns the value of the assignment with [configKey] as the server sent it. Null when there's no such assignment. */
    public fun getString(configKey: String): String? = bridge?.getString(configKey)
}

private val bridge: NativeRemoteConfigBridge? get() = JustTrackSdk.bridge?.remoteConfig

private fun requireBridge(): NativeRemoteConfigBridge = bridge ?: throw SdkNotTrackingException("The SDK isn't initialized.", null)
