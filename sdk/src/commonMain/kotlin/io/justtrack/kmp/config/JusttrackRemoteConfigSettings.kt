package io.justtrack.kmp.config

/**
 * Settings for [RemoteConfig.setConfig].
 *
 * @property minimumFetchIntervalInSeconds how long after a fetch [RemoteConfig.fetch] keeps the stored assignments and
 * sends no request. The SDK uses 3600 (1 hour) until you set another value.
 */
public data class JusttrackRemoteConfigSettings(val minimumFetchIntervalInSeconds: Long)
