package io.justtrack.kmp.ads

import io.justtrack.kmp.JustTrackSdk
import io.justtrack.kmp.events.Money

/**
 * An ad the user saw and the revenue it generated, for [JustTrackSdk.forwardAdImpression].
 *
 * The SDK checks the impression only when you forward it. The values can have up to 4095 printable ISO 8859-1 characters.
 * On Android, [unit] must not be empty; on iOS, the SDK leaves an empty one out.
 *
 * @property unit the ad's format: one of the [AdUnit.encodedName]s, or any other format.
 * @property sdkName the name of the ad SDK that showed the ad.
 * @property network the ad network that provided the ad, or null.
 * @property placement the ad's placement in the app, or null.
 * @property testGroup the user's test group if you A/B test, or null.
 * @property segmentName the name of the ad's segment, or null.
 * @property instanceName the name of the ad's instance, or null.
 * @property bundleId the bundle ID of the advertised app, or null.
 * @property revenue the revenue the ad generated, or null. It can be zero but must not be negative, see [Money] for its
 * other limits.
 */
public data class AdImpression(
    val unit: String,
    val sdkName: String,
    val network: String? = null,
    val placement: String? = null,
    val testGroup: String? = null,
    val segmentName: String? = null,
    val instanceName: String? = null,
    val bundleId: String? = null,
    val revenue: Money? = null,
) {
    /** An impression of an ad in one of the [AdUnit] formats. */
    public constructor(
        unit: AdUnit,
        sdkName: String,
        network: String? = null,
        placement: String? = null,
        testGroup: String? = null,
        segmentName: String? = null,
        instanceName: String? = null,
        bundleId: String? = null,
        revenue: Money? = null,
    ) : this(unit.encodedName, sdkName, network, placement, testGroup, segmentName, instanceName, bundleId, revenue)
}
