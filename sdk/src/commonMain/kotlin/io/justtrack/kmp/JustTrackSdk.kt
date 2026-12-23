package io.justtrack.kmp

import io.justtrack.kmp.ads.AdImpression
import io.justtrack.kmp.attribution.AdvertiserIdInfo
import io.justtrack.kmp.attribution.Attribution
import io.justtrack.kmp.config.RemoteConfig
import io.justtrack.kmp.exceptions.JustTrackException
import io.justtrack.kmp.exceptions.SdkNotTrackingException
import kotlinx.coroutines.CompletableDeferred
import kotlin.concurrent.Volatile
import kotlin.coroutines.cancellation.CancellationException

/**
 * The justtrack SDK. Call [initialize] once at app start. Before that, [track], [forwardAdImpression], [getAttribution],
 * [getInstallInstanceId], [getAdvertiserIdInfo], [anonymize], [setUserId] and the suspend calls of [remoteConfig] fail,
 * [requestTrackingAuthorization] works and the other calls do nothing.
 */
@Suppress("TooManyFunctions") // One function per API call.
public object JustTrackSdk {
    // Needs no lock: the native builders have one, so two threads that initialize at once get bridges to the same SDK.
    // Internal, so that RemoteConfig can read it and tests can reset it.
    @Volatile
    internal var bridge: NativeSdkBridge? = null

    /** Whether the SDK was started and not stopped since. False before [initialize]. Can be read on any thread. */
    public val isRunning: Boolean get() = bridge?.isRunning ?: false

    /** The remote config of A/B tests. */
    public val remoteConfig: RemoteConfig = RemoteConfig()

    /**
     * Initializes the SDK and starts it, unless [manualStart] is true.
     *
     * Call it in `Application.onCreate` on Android, and at app start on the main thread on iOS. Once it succeeded, further
     * calls do nothing: the SDK keeps its first options and its running state. When it throws, you can call it again.
     *
     * @param apiToken the app's API token. The Android app and the iOS app have different ones.
     * @param manualStart true to track nothing until you call [start], for example once the user agreed.
     * @param loggingEnabled true to write the SDK's logs to Logcat or the iOS device log. Errors always go to Logcat.
     * @param serverUrl the server to use instead of `https://justtrack.io`. It must start with `http://` or `https://`, but
     * the SDK always sends its requests with HTTPS.
     * @param userId your own ID for the user, which the SDK sends when it starts, like [setUserId]. It must be 1 to 4095
     * printable ASCII characters (U+0020 to U+007E).
     * @throws JustTrackException when [apiToken] is empty, when [serverUrl] doesn't start with `http://` or `https://` or the
     * SDK can't parse it, when [userId] is invalid or, on iOS, when not called on the main thread.
     */
    @Throws(JustTrackException::class)
    public fun initialize(
        context: JustTrackContext,
        apiToken: String,
        manualStart: Boolean = false,
        loggingEnabled: Boolean = false,
        serverUrl: String? = null,
        userId: String? = null,
    ) {
        initialize(SdkOptions(apiToken, manualStart, loggingEnabled, serverUrl, userId = userId)) { createNativeSdkBridge(context, it) }
    }

    internal fun initialize(options: SdkOptions, bridgeFactory: NativeSdkBridgeFactory) {
        if (bridge != null) return
        options.requireValid()
        bridge = bridgeFactory.create(options)
    }

    /**
     * Starts tracking, also again after [stop]. Does nothing before [initialize].
     *
     * Can be called on any thread on Android. On iOS, call it on the main thread, because the first start reads from UIKit.
     */
    public fun start() {
        bridge?.start()
    }

    /**
     * Stops tracking until the next [start]. Events tracked before can still be sent. Does nothing before [initialize].
     *
     * Can be called on any thread.
     */
    public fun stop() {
        bridge?.stop()
    }

    /**
     * Tracks [event]: the SDK adds the global dimensions, stores the event and sends it to the server. Changing [event]
     * afterwards doesn't change what the SDK sends, so you can also track it again.
     *
     * Can be called on any thread.
     *
     * @return the outcome. It fails with [SdkNotTrackingException] before [initialize] and while the SDK isn't running, and
     * with [JustTrackException] when [event] is invalid, see [AppEvent].
     */
    public fun track(event: AppEvent): TrackingResult = TrackingResult(bridge?.track(event) ?: notInitialized())

    /**
     * Forwards [adImpression] with its revenue: the SDK stores it and sends it to the justtrack server.
     *
     * Can be called on any thread.
     *
     * @return the outcome. It fails with [SdkNotTrackingException] before [initialize] and while the SDK isn't running, and
     * with [JustTrackException] when [adImpression] is invalid, see [AdImpression].
     */
    public fun forwardAdImpression(adImpression: AdImpression): TrackingResult =
        TrackingResult(bridge?.forwardAdImpression(adImpression) ?: notInitialized())

    /**
     * Sets the global dimension `jt_global_0`, which the SDK adds to every event tracked from now on, unless the event has
     * its own value. The SDK keeps it across app restarts until you set another value, or null to remove it. It ignores an
     * invalid value and logs a warning.
     *
     * Also works before [start], but does nothing before [initialize]. Can be called on any thread.
     */
    public fun setGlobalDimension0(value: String?) {
        bridge?.setGlobalDimension0(value)
    }

    /** Sets the global dimension `jt_global_1`, like [setGlobalDimension0]. */
    public fun setGlobalDimension1(value: String?) {
        bridge?.setGlobalDimension1(value)
    }

    /** Sets the global dimension `jt_global_2`, like [setGlobalDimension0]. */
    public fun setGlobalDimension2(value: String?) {
        bridge?.setGlobalDimension2(value)
    }

    /**
     * Returns the user's [Attribution]: the campaign, channel and partner the user came from.
     *
     * Suspends until the SDK has it. After the install, the SDK gets it from the justtrack server. Then it keeps it and
     * usually returns it at once, also after the app restarts.
     *
     * Can be called on any thread. Cancelling the call only stops the waiting, not the request.
     *
     * @throws SdkNotTrackingException before [initialize] and while the SDK isn't running.
     * @throws JustTrackException when the SDK can't get the attribution, for example while the device is offline. Call it
     * again later.
     */
    @Throws(JustTrackException::class, CancellationException::class)
    public suspend fun getAttribution(): Attribution {
        val bridge = bridge ?: throw SdkNotTrackingException("The SDK isn't initialized.", null)
        return bridge.getAttribution()
    }

    /**
     * Returns the ID of this install of the app. The SDK keeps it across app restarts, but the justtrack server can replace
     * it when it attributes the user.
     *
     * Can be called on any thread. Cancelling the call only stops the waiting.
     *
     * @throws SdkNotTrackingException before [initialize] and while the SDK isn't running.
     */
    @Throws(JustTrackException::class, CancellationException::class)
    public suspend fun getInstallInstanceId(): String {
        val bridge = bridge ?: throw SdkNotTrackingException("The SDK isn't initialized.", null)
        return bridge.getInstallInstanceId()
    }

    /**
     * Returns the device's advertiser ID and whether ad tracking is limited, see [AdvertiserIdInfo].
     *
     * Suspends until the SDK has read them at its start. On iOS, if the App Tracking Transparency prompt is open when the SDK
     * starts, that's once the user answered it. Then the SDK returns the same values until the app restarts, also when it
     * couldn't read the advertiser ID. On iOS, there is one exception: the SDK adds the IDFA once the user allowed tracking
     * and its attribution request in progress has finished.
     *
     * Can be called on any thread. Cancelling the call only stops the waiting.
     *
     * @throws SdkNotTrackingException before [initialize] and while the SDK isn't running.
     */
    @Throws(JustTrackException::class, CancellationException::class)
    public suspend fun getAdvertiserIdInfo(): AdvertiserIdInfo {
        val bridge = bridge ?: throw SdkNotTrackingException("The SDK isn't initialized.", null)
        return bridge.getAdvertiserIdInfo()
    }

    /**
     * Asks the justtrack server to delete the data that identifies the user, and returns once the server got the request.
     * Doesn't stop the SDK: call [stop] to track nothing more.
     *
     * Can be called on any thread. Cancelling the call only stops the waiting, not the request.
     *
     * @throws SdkNotTrackingException before [initialize] and while the SDK isn't running.
     * @throws JustTrackException when the request failed.
     */
    @Throws(JustTrackException::class, CancellationException::class)
    public suspend fun anonymize() {
        val bridge = bridge ?: throw SdkNotTrackingException("The SDK isn't initialized.", null)
        bridge.anonymize().await()
    }

    /**
     * Returns whether the user allows tracking.
     *
     * On iOS, it asks for App Tracking Transparency: once the app is active, it shows the system prompt and returns the
     * user's answer. If the user already decided, it returns that decision without a prompt. Before iOS 14, it returns
     * whether the user allows ad tracking. The app's `Info.plist` needs `NSUserTrackingUsageDescription`.
     *
     * On Android, it returns true.
     *
     * Also works before [initialize]. Can be called on any thread. Cancelling the call only stops the waiting, not the
     * prompt.
     */
    @Throws(CancellationException::class)
    public suspend fun requestTrackingAuthorization(): Boolean = requestNativeTrackingAuthorization().await()

    /**
     * Sends [userId], your own ID for the user, to the justtrack server. Calling it again with the same ID sends nothing
     * once the server got it, also after the app restarts. With [manualStart][initialize], pass the ID to [initialize]
     * instead: this call doesn't send before [start].
     *
     * [userId] must be 1 to 4095 printable ASCII characters (U+0020 to U+007E). When sending fails, the SDK keeps the ID
     * and sends it again at the next app start or once the device is online again. On iOS, the call returns once the
     * server got the ID. On Android, it also returns when sending failed.
     *
     * Can be called on any thread. Cancelling the call only stops the waiting, not the request.
     *
     * @throws SdkNotTrackingException before [initialize] and while the SDK isn't running, except before the first [start]
     * on iOS, where it waits.
     * @throws JustTrackException when [userId] is invalid or, on iOS, when sending failed, for example while the device is
     * offline.
     */
    @Throws(JustTrackException::class, CancellationException::class)
    public suspend fun setUserId(userId: String) {
        val bridge = bridge ?: throw SdkNotTrackingException("The SDK isn't initialized.", null)
        bridge.setUserId(userId).await()
    }

    private fun notInitialized() =
        CompletableDeferred<Nothing>().apply { completeExceptionally(SdkNotTrackingException("The SDK isn't initialized.", null)) }
}
