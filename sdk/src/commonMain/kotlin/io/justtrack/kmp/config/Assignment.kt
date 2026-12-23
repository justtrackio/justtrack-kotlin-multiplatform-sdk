package io.justtrack.kmp.config

/**
 * A value that the justtrack server assigned to the user for an A/B test.
 *
 * @property configKey the key that the getters of [RemoteConfig] read the value with.
 * @property configValue the value as the server sent it.
 * @property experimentId the ID of the A/B test. [RemoteConfig.activate] takes it.
 * @property isPending whether [RemoteConfig.activate] still sends the A/B test.
 */
public data class Assignment(
    val configKey: String,
    val configValue: String,
    val experimentId: String,
    val isPending: Boolean,
)
