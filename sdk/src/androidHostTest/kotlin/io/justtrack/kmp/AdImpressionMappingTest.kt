package io.justtrack.kmp

import io.justtrack.kmp.ads.AdImpression
import io.justtrack.kmp.ads.AdUnit
import io.justtrack.kmp.events.Money
import kotlin.test.Test
import kotlin.test.assertEquals
import io.justtrack.ads.AdImpression as NativeAdImpression
import io.justtrack.ads.AdUnit as NativeAdUnit

class AdImpressionMappingTest {
    @Test
    fun buildsTheNativeAdImpressionWithEveryField() {
        val revenue = Money(value = 0.015, currency = "EUR")
        val nativeAdImpression = AdImpression(
            unit = AdUnit.RewardedInterstitial,
            sdkName = "sdk",
            network = "network",
            placement = "placement",
            testGroup = "test group",
            segmentName = "segment",
            instanceName = "instance",
            bundleId = "bundle id",
            revenue = revenue,
        ).toNative()

        assertEquals(
            NativeAdImpression(
                unit = "rewarded_interstitial",
                sdkName = "sdk",
                network = "network",
                placement = "placement",
                testGroup = "test group",
                segmentName = "segment",
                instanceName = "instance",
                bundleId = "bundle id",
            ),
            // The native Money has no equals(), so its fields are compared below.
            nativeAdImpression.copy(revenue = null),
        )
        assertEquals(revenue.value to revenue.currency, nativeAdImpression.revenue?.let { it.value to it.currency })
    }

    @Test
    fun buildsTheNativeAdImpressionWithoutTheOptionalFields() {
        assertEquals(NativeAdImpression(unit = "custom unit", sdkName = "sdk"), AdImpression(unit = "custom unit", sdkName = "sdk").toNative())
    }

    @Test
    fun hasTheNativeAdUnits() {
        AdUnit.entries.forEach { assertEquals(NativeAdUnit.valueOf(it.name).encodedName, it.encodedName, it.name) }
    }
}
