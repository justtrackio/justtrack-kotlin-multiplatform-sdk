package io.justtrack.kmp.attribution

/**
 * The attribution of the user: where the user came from, as the justtrack server decided it.
 *
 * @property userType the type of the install, for example `acquisition` or `retargeting`.
 * @property campaign the campaign the user was attributed to.
 * @property channel the channel the user was attributed to.
 * @property partner the partner the user was attributed to.
 * @property sourceId the ID of the source the user was attributed to, or null if there is none.
 * @property sourceBundleId the bundle ID of the source, or null if there is none.
 * @property sourcePlacement the placement in the source, or null if there is none.
 * @property adsetId the ID of the ad set, or null if there is none.
 * @property createdAt when the attribution was created, in milliseconds since 1.1.1970.
 * @property isRedownload whether the user had installed the app before.
 */
public data class Attribution(
    val userType: String,
    val campaign: Campaign,
    val channel: Channel,
    val partner: Partner,
    val sourceId: String?,
    val sourceBundleId: String?,
    val sourcePlacement: String?,
    val adsetId: String?,
    val createdAt: Long,
    val isRedownload: Boolean,
)
