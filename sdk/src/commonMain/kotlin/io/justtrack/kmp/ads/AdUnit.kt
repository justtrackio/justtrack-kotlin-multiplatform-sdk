package io.justtrack.kmp.ads

/**
 * The format of an ad: where it shows up in the app. For any other format, give [AdImpression] the format as a `String`.
 *
 * @property encodedName the name the SDK sends, for example `rewarded_interstitial`.
 */
public enum class AdUnit(public val encodedName: String) {
    /** A banner at the top or bottom of the screen. */
    Banner("banner"),

    /** A full-screen ad at a natural break, for example after a level. */
    Interstitial("interstitial"),

    /** An ad that rewards the user for watching a video or playing a playable ad. */
    Rewarded("rewarded"),

    /** A full-screen ad at a natural break that rewards the user for watching it. */
    RewardedInterstitial("rewarded_interstitial"),

    /** An ad that matches the look of the app and shows inline with its content. */
    Native("native"),

    /** An ad that shows while the app opens or comes back to the foreground. */
    AppOpen("app_open"),
}
