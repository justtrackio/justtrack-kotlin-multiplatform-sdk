package io.justtrack.kmp

import io.justtrack.kmp.ads.AdImpression
import io.justtrack.kmp.attribution.AdvertiserIdInfo
import io.justtrack.kmp.attribution.Attribution
import io.justtrack.kmp.attribution.Campaign
import io.justtrack.kmp.attribution.Channel
import io.justtrack.kmp.attribution.Partner
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Deferred

internal class FakeNativeSdkBridge : NativeSdkBridge {
    override var isRunning = false
        private set
    override val remoteConfig = FakeNativeRemoteConfigBridge()
    val trackedEvents = mutableListOf<AppEvent>()

    /** The values set per global dimension, by its number. */
    val globalDimensions = mutableMapOf<Int, String?>()

    /** What [track] returns. */
    var trackingResult: Deferred<*> = CompletableDeferred(Unit)

    val forwardedAdImpressions = mutableListOf<AdImpression>()

    /** What [forwardAdImpression] returns. */
    var adImpressionResult: Deferred<*> = CompletableDeferred(Unit)

    /** What [getAttribution] returns. */
    val attribution = Attribution(
        userType = "acquisition",
        campaign = Campaign("campaign-id", "campaign", "acquisition", isOrganic = false),
        channel = Channel(1, "channel", isIncent = false),
        partner = Partner(2, "partner"),
        sourceId = null,
        sourceBundleId = null,
        sourcePlacement = null,
        adsetId = null,
        createdAt = 0,
        isRedownload = false,
    )

    /** What [getInstallInstanceId] returns. */
    val installInstanceId = "install-instance-id"

    /** What [getAdvertiserIdInfo] returns. */
    val advertiserIdInfo = AdvertiserIdInfo("advertiser-id", isLimitedAdTracking = false)

    var anonymizeCalls = 0
        private set

    /** What [anonymize] returns. */
    var anonymizeResult: Deferred<*> = CompletableDeferred(Unit)

    val userIds = mutableListOf<String>()

    /** What [setUserId] returns. */
    var userIdResult: Deferred<*> = CompletableDeferred(Unit)

    override fun start() {
        isRunning = true
    }

    override fun stop() {
        isRunning = false
    }

    override fun track(event: AppEvent): Deferred<*> {
        trackedEvents += event
        return trackingResult
    }

    override fun forwardAdImpression(adImpression: AdImpression): Deferred<*> {
        forwardedAdImpressions += adImpression
        return adImpressionResult
    }

    override fun setGlobalDimension0(value: String?) {
        globalDimensions[0] = value
    }

    override fun setGlobalDimension1(value: String?) {
        globalDimensions[1] = value
    }

    override fun setGlobalDimension2(value: String?) {
        globalDimensions[2] = value
    }

    override suspend fun getAttribution(): Attribution = attribution

    override suspend fun getInstallInstanceId(): String = installInstanceId

    override suspend fun getAdvertiserIdInfo(): AdvertiserIdInfo = advertiserIdInfo

    override fun anonymize(): Deferred<*> {
        anonymizeCalls++
        return anonymizeResult
    }

    override fun setUserId(userId: String): Deferred<*> {
        userIds += userId
        return userIdResult
    }
}
