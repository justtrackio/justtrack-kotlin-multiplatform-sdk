package io.justtrack.kmp.attribution

import io.justtrack.kmp.JustTrackSdk

/**
 * The device's advertiser ID and whether ad tracking is limited.
 *
 * @property advertiserId the GAID on Android, the IDFA on iOS, as a lowercase UUID. Null when the device doesn't share it,
 * for example because the user limited ad tracking, or when the SDK couldn't read it.
 * @property isLimitedAdTracking whether ad tracking is limited. On iOS, it's true exactly when there is no IDFA, for example
 * before the user allowed tracking, see [JustTrackSdk.requestTrackingAuthorization]. On Android, it's true when the user
 * limited ad tracking, also on devices that still share the GAID then, and when the device doesn't share the GAID. It's
 * false without a GAID when the SDK couldn't read it.
 */
public data class AdvertiserIdInfo(
    val advertiserId: String?,
    val isLimitedAdTracking: Boolean,
)
