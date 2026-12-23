package io.justtrack.kmp

import io.justtrack.kmp.ads.AdImpression
import io.justtrack.kmp.attribution.AdvertiserIdInfo
import io.justtrack.kmp.attribution.Attribution
import io.justtrack.kmp.attribution.Campaign
import io.justtrack.kmp.attribution.Channel
import io.justtrack.kmp.attribution.Partner
import io.justtrack.kmp.internal.shim.JTKAdvertiserIdInfo
import io.justtrack.kmp.internal.shim.JTKAttribution
import io.justtrack.kmp.internal.shim.JTKSdk
import kotlinx.cinterop.ObjCObjectVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Deferred
import platform.Foundation.NSDate
import platform.Foundation.NSError
import platform.Foundation.NSURLErrorDomain
import platform.Foundation.timeIntervalSince1970
import kotlin.math.roundToLong

private const val MILLISECONDS_PER_SECOND = 1000

internal actual fun createNativeSdkBridge(context: JustTrackContext, options: SdkOptions): NativeSdkBridge = memScoped {
    val nativeError = alloc<ObjCObjectVar<NSError?>>()
    val sdk = JTKSdk.initializeWithApiToken(
        apiToken = options.apiToken,
        manualStart = options.manualStart,
        loggingEnabled = options.loggingEnabled,
        serverUrl = options.serverUrl,
        userId = options.userId,
        error = nativeError.ptr,
    )
    if (sdk == null) {
        val error = nativeError.value
        throw if (error?.domain == NSURLErrorDomain) options.invalidServerUrl(null) else error.toJustTrackException()
    }
    NativeSdkBridgeImpl(sdk)
}

internal actual fun requestNativeTrackingAuthorization(): Deferred<Boolean> {
    val authorized = CompletableDeferred<Boolean>()
    JTKSdk.requestTrackingAuthorizationWithCompletion { authorized.complete(it) }
    return authorized
}

@Suppress("TooManyFunctions") // One function per API call.
private class NativeSdkBridgeImpl(private val sdk: JTKSdk) : NativeSdkBridge {
    override val isRunning: Boolean get() = sdk.isRunning()

    override val remoteConfig: NativeRemoteConfigBridge = NativeRemoteConfigBridgeImpl(sdk)

    override fun start() {
        sdk.start()
    }

    override fun stop() {
        sdk.stop()
    }

    override fun track(event: AppEvent): Deferred<*> = deferredVoid { completion ->
        sdk.trackWithName(
            name = event.name,
            // The binding takes a Map<Any?, *>, and a Map<String, String> isn't one: Map's key type is invariant.
            dimensions = event.dimensions.toMap<Any?, String>(),
            value = event.value,
            unit = event.unit?.toString(),
            currency = event.currency,
            completion = completion,
        )
    }

    override fun forwardAdImpression(adImpression: AdImpression): Deferred<*> = deferredVoid { completion ->
        sdk.forwardAdImpressionWithUnit(
            unit = adImpression.unit,
            sdkName = adImpression.sdkName,
            network = adImpression.network,
            placement = adImpression.placement,
            testGroup = adImpression.testGroup,
            segmentName = adImpression.segmentName,
            instanceName = adImpression.instanceName,
            bundleId = adImpression.bundleId,
            revenue = adImpression.revenue?.value ?: 0.0,
            currency = adImpression.revenue?.currency,
            completion = completion,
        )
    }

    override fun setGlobalDimension0(value: String?) {
        sdk.setGlobalDimension0(value)
    }

    override fun setGlobalDimension1(value: String?) {
        sdk.setGlobalDimension1(value)
    }

    override fun setGlobalDimension2(value: String?) {
        sdk.setGlobalDimension2(value)
    }

    override suspend fun getAttribution(): Attribution =
        deferredValue<JTKAttribution> { sdk.getAttributionWithCompletion(it) }.await().toAttribution()

    override suspend fun getInstallInstanceId(): String = deferredValue<String> { sdk.getInstallInstanceIdWithCompletion(it) }.await()

    override suspend fun getAdvertiserIdInfo(): AdvertiserIdInfo =
        deferredValue<JTKAdvertiserIdInfo> { sdk.getAdvertiserIdInfoWithCompletion(it) }.await().toAdvertiserIdInfo()

    override fun anonymize(): Deferred<*> = deferredVoid(sdk::anonymizeWithCompletion)

    override fun setUserId(userId: String): Deferred<*> = deferredVoid { sdk.setUserId(userId, it) }
}

private fun JTKAttribution.toAttribution() = Attribution(
    userType = userType(),
    campaign = Campaign(campaignId(), campaignName(), campaignType(), campaignIsOrganic()),
    channel = Channel(channelId().toInt(), channelName(), channelIsIncent()),
    partner = Partner(partnerId().toInt(), partnerName()),
    sourceId = sourceId(),
    sourceBundleId = sourceBundleId(),
    sourcePlacement = sourcePlacement(),
    adsetId = adsetId(),
    createdAt = createdAt().toEpochMilliseconds(),
    isRedownload = isRedownload(),
)

private fun JTKAdvertiserIdInfo.toAdvertiserIdInfo() = AdvertiserIdInfo(advertiserId(), isLimitedAdTracking())

// Rounds: NSDate's seconds times 1000 can come out just below the millisecond.
internal fun NSDate.toEpochMilliseconds(): Long = (timeIntervalSince1970 * MILLISECONDS_PER_SECOND).roundToLong()
