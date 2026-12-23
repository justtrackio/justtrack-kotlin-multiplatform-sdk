package io.justtrack.kmp

import io.justtrack.kmp.exceptions.JustTrackException

private const val MAX_USER_ID_LENGTH = 4095
private val PRINTABLE_ASCII = ' '..'~'

/** The options of [JustTrackSdk.initialize], as the app passed them. */
internal data class SdkOptions(
    val apiToken: String,
    val manualStart: Boolean,
    val loggingEnabled: Boolean,
    val serverUrl: String?,
    val userId: String? = null,
) {
    @Suppress("ThrowsCount") // One throw per option, so that the error names the wrong one.
    fun requireValid() {
        if (apiToken.isEmpty()) throw JustTrackException("The API token must not be empty.", null)
        if (serverUrl != null && !serverUrl.startsWith("http://", ignoreCase = true) && !serverUrl.startsWith("https://", ignoreCase = true)) {
            throw invalidServerUrl(null)
        }
        if (userId != null && !userId.isValidUserId()) {
            throw JustTrackException("The user ID must be 1 to $MAX_USER_ID_LENGTH printable ASCII characters (U+0020 to U+007E).", null)
        }
    }

    /** Also for URLs that only the native SDK rejects, because its error doesn't say which option is wrong. */
    fun invalidServerUrl(cause: Throwable?): JustTrackException =
        JustTrackException("The server URL \"$serverUrl\" is invalid. It must be a URL that starts with http:// or https://.", cause)
}

// The rule of the native SDKs: their builders throw for any other user ID.
private fun String.isValidUserId() = length in 1..MAX_USER_ID_LENGTH && all { it in PRINTABLE_ASCII }
