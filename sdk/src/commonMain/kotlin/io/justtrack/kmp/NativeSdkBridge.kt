package io.justtrack.kmp

import io.justtrack.kmp.ads.AdImpression
import io.justtrack.kmp.attribution.AdvertiserIdInfo
import io.justtrack.kmp.attribution.Attribution
import io.justtrack.kmp.exceptions.JustTrackException
import kotlinx.coroutines.Deferred

/**
 * The native SDK of the platform.
 *
 * Keep it for as long as the SDK should run, because the native SDKs only keep a weak reference to themselves.
 */
@Suppress("TooManyFunctions") // One function per API call.
internal interface NativeSdkBridge {
    val isRunning: Boolean

    val remoteConfig: NativeRemoteConfigBridge

    fun start()

    fun stop()

    /** Tracks a new native event with [event]'s fields, because the native SDKs add dimensions to the event they track. */
    fun track(event: AppEvent): Deferred<*>

    fun forwardAdImpression(adImpression: AdImpression): Deferred<*>

    fun setGlobalDimension0(value: String?)

    fun setGlobalDimension1(value: String?)

    fun setGlobalDimension2(value: String?)

    suspend fun getAttribution(): Attribution

    suspend fun getInstallInstanceId(): String

    suspend fun getAdvertiserIdInfo(): AdvertiserIdInfo

    fun anonymize(): Deferred<*>

    fun setUserId(userId: String): Deferred<*>
}

internal fun interface NativeSdkBridgeFactory {
    fun create(options: SdkOptions): NativeSdkBridge
}

/**
 * Builds the native SDK, or gets the one that already exists, running or not, and ignores the options.
 *
 * @throws JustTrackException when the native SDK rejects the server URL or, on iOS, can't be built, for example because
 * this isn't the main thread.
 */
internal expect fun createNativeSdkBridge(context: JustTrackContext, options: SdkOptions): NativeSdkBridge

/** Whether the user allows tracking. Not part of the bridge, because it also works before [JustTrackSdk.initialize]. Never fails. */
internal expect fun requestNativeTrackingAuthorization(): Deferred<Boolean>
