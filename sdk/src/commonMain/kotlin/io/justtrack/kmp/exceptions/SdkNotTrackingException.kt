package io.justtrack.kmp.exceptions

/**
 * The SDK isn't running, because it wasn't initialized or started yet, or was stopped. Retry once it runs.
 */
public class SdkNotTrackingException internal constructor(
    message: String?,
    cause: Throwable?,
) : JustTrackException(message, cause)
