package io.justtrack.kmp.ads

import io.justtrack.kmp.FakeNativeSdkBridge
import io.justtrack.kmp.JustTrackSdk
import io.justtrack.kmp.SdkOptions
import io.justtrack.kmp.events.Money
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class AdImpressionTest {
    @AfterTest
    fun resetSdk() {
        JustTrackSdk.bridge = null
    }

    @Test
    fun takesTheEncodedNameOfAnAdUnit() {
        assertEquals(AdImpression("rewarded_interstitial", "sdk"), AdImpression(AdUnit.RewardedInterstitial, "sdk"))
    }

    @Test
    fun hasOnlyTheAdUnitsOfBothNativeSdks() {
        assertEquals(
            listOf("banner", "interstitial", "rewarded", "rewarded_interstitial", "native", "app_open"),
            AdUnit.entries.map { it.encodedName },
        )
    }

    @Test
    fun passesEveryFieldToTheBridge() {
        val bridge = FakeNativeSdkBridge()
        JustTrackSdk.initialize(SdkOptions("prod-token", manualStart = true, loggingEnabled = false, serverUrl = null)) { bridge }

        JustTrackSdk.forwardAdImpression(
            AdImpression(AdUnit.Rewarded, "sdk", "network", "placement", "test group", "segment", "instance", "bundle id", Money(0.015, "USD")),
        )
        JustTrackSdk.forwardAdImpression(AdImpression(AdUnit.Banner, "sdk"))
        assertEquals(
            listOf(
                AdImpression(
                    unit = "rewarded",
                    sdkName = "sdk",
                    network = "network",
                    placement = "placement",
                    testGroup = "test group",
                    segmentName = "segment",
                    instanceName = "instance",
                    bundleId = "bundle id",
                    revenue = Money(0.015, "USD"),
                ),
                AdImpression(
                    unit = "banner",
                    sdkName = "sdk",
                    network = null,
                    placement = null,
                    testGroup = null,
                    segmentName = null,
                    instanceName = null,
                    bundleId = null,
                    revenue = null,
                ),
            ),
            bridge.forwardedAdImpressions,
        )
    }
}
