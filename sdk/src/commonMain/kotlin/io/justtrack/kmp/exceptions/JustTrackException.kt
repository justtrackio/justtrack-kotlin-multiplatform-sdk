package io.justtrack.kmp.exceptions

/**
 * An error of the SDK. [message] says what went wrong.
 *
 * On Android, [cause] can be the justtrack Android SDK's exception; on iOS, it's always null.
 */
public open class JustTrackException internal constructor(
    message: String?,
    cause: Throwable?,
) : Exception(message, cause)
