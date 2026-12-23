package io.justtrack.kmp

import androidx.annotation.VisibleForTesting
import io.justtrack.JustTrackSdkBuilder
import io.justtrack.kmp.ads.AdImpression
import io.justtrack.kmp.attribution.AdvertiserIdInfo
import io.justtrack.kmp.attribution.Attribution
import io.justtrack.kmp.attribution.Campaign
import io.justtrack.kmp.attribution.Channel
import io.justtrack.kmp.attribution.Partner
import io.justtrack.kmp.events.Unit
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Deferred
import java.net.MalformedURLException
import io.justtrack.AppEvent as NativeAppEvent
import io.justtrack.JustTrackSdk as NativeSdk
import io.justtrack.ads.AdImpression as NativeAdImpression
import io.justtrack.attribution.AdvertiserIdInfo as NativeAdvertiserIdInfo
import io.justtrack.attribution.Attribution as NativeAttribution
import io.justtrack.events.Money as NativeMoney
import io.justtrack.events.Unit as NativeUnit

internal actual fun createNativeSdkBridge(context: JustTrackContext, options: SdkOptions): NativeSdkBridge {
    val builder = JustTrackSdkBuilder(context.application, options.apiToken)
        .setManualStart(options.manualStart)
        .setLoggingEnabled(options.loggingEnabled)
    options.userId?.let(builder::setUserId)
    try {
        options.serverUrl?.let(builder::setServerUrl)
    } catch (e: MalformedURLException) {
        throw options.invalidServerUrl(e)
    }
    return NativeSdkBridgeImpl(builder.build())
}

// Android has nothing like iOS's App Tracking Transparency.
internal actual fun requestNativeTrackingAuthorization(): Deferred<Boolean> = CompletableDeferred(true)

@Suppress("TooManyFunctions") // One function per API call.
private class NativeSdkBridgeImpl(private val sdk: NativeSdk) : NativeSdkBridge {
    override val isRunning: Boolean get() = sdk.isRunning

    override val remoteConfig: NativeRemoteConfigBridge = NativeRemoteConfigBridgeImpl(sdk.remoteConfig)

    override fun start() {
        sdk.start()
    }

    override fun stop() {
        sdk.stop()
    }

    override fun track(event: AppEvent): Deferred<*> = sdk.track(event.toNative()).asDeferred()

    override fun forwardAdImpression(adImpression: AdImpression): Deferred<*> = sdk.forwardAdImpression(adImpression.toNative()).asDeferred()

    override fun setGlobalDimension0(value: String?) {
        sdk.setGlobalDimension0(value)
    }

    override fun setGlobalDimension1(value: String?) {
        sdk.setGlobalDimension1(value)
    }

    override fun setGlobalDimension2(value: String?) {
        sdk.setGlobalDimension2(value)
    }

    override suspend fun getAttribution(): Attribution = sdk.attribution.asDeferred().await().toAttribution()

    override suspend fun getInstallInstanceId(): String = sdk.installInstanceId.asDeferred().await()

    override suspend fun getAdvertiserIdInfo(): AdvertiserIdInfo = sdk.advertiserIdInfo.asDeferred().await().toAdvertiserIdInfo()

    // The native interface declares the future nullable, but its only implementation always returns one.
    override fun anonymize(): Deferred<*> = checkNotNull(sdk.anonymize()).asDeferred()

    override fun setUserId(userId: String): Deferred<*> = sdk.setUserId(userId).asDeferred()
}

@VisibleForTesting
internal fun AppEvent.toNative(): NativeAppEvent {
    val nativeEvent = NativeAppEvent(name, dimensions)
    unit?.let { nativeEvent.setValue(value, it.toNative()) }
    currency?.let { nativeEvent.setValue(NativeMoney(value, it)) }
    return nativeEvent
}

@VisibleForTesting
internal fun AdImpression.toNative() = NativeAdImpression(
    unit = unit,
    sdkName = sdkName,
    network = network,
    placement = placement,
    testGroup = testGroup,
    segmentName = segmentName,
    instanceName = instanceName,
    bundleId = bundleId,
    revenue = revenue?.let { NativeMoney(it.value, it.currency) },
)

private fun Unit.toNative(): NativeUnit = when (this) {
    Unit.COUNT -> NativeUnit.COUNT
    Unit.MILLISECONDS -> NativeUnit.MILLISECONDS
    Unit.SECONDS -> NativeUnit.SECONDS
}

@VisibleForTesting
internal fun NativeAttribution.toAttribution() = Attribution(
    userType = userType,
    campaign = Campaign(campaign.id, campaign.name, campaign.type, campaign.isOrganic),
    channel = Channel(channel.id, channel.name, channel.isIncent),
    partner = Partner(partner.id, partner.name),
    sourceId = sourceId,
    sourceBundleId = sourceBundleId,
    sourcePlacement = sourcePlacement,
    adsetId = adsetId,
    createdAt = createdAt.time,
    isRedownload = isRedownload,
)

@VisibleForTesting
internal fun NativeAdvertiserIdInfo.toAdvertiserIdInfo() = AdvertiserIdInfo(advertiserId, isLimitedAdTracking)
