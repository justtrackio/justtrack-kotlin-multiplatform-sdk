package io.justtrack.kmp.attribution

/**
 * The channel a user was attributed to.
 *
 * @property id the channel's ID.
 * @property name the channel's name.
 * @property isIncent whether the channel is marked as giving users an incentive to install the app.
 */
public data class Channel(
    val id: Int,
    val name: String,
    val isIncent: Boolean,
)
