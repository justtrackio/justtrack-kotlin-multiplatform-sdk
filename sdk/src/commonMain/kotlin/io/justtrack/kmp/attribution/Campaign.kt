package io.justtrack.kmp.attribution

/**
 * The campaign a user was attributed to.
 *
 * @property id the campaign's ID.
 * @property name the campaign's name.
 * @property type the campaign's type, for example `acquisition` or `retargeting`.
 * @property isOrganic whether the install is organic: the user didn't come through an ad.
 */
public data class Campaign(
    val id: String,
    val name: String,
    val type: String,
    val isOrganic: Boolean,
)
