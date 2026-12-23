package io.justtrack.kmp

import io.justtrack.kmp.attribution.AdvertiserIdInfo
import io.justtrack.kmp.attribution.Attribution
import io.justtrack.kmp.attribution.Campaign
import io.justtrack.kmp.attribution.Channel
import io.justtrack.kmp.attribution.Partner
import java.util.Date
import kotlin.test.Test
import kotlin.test.assertEquals
import io.justtrack.attribution.AdvertiserIdInfo as NativeAdvertiserIdInfo
import io.justtrack.attribution.Attribution as NativeAttribution
import io.justtrack.attribution.Campaign as NativeCampaign
import io.justtrack.attribution.Channel as NativeChannel
import io.justtrack.attribution.Partner as NativePartner

class AttributionMappingTest {
    @Test
    fun mapsEveryFieldOfTheAttribution() {
        val nativeAttribution = FakeAttribution(
            userType = "user type",
            campaign = FakeCampaign(id = "campaign id", name = "campaign name", type = "campaign type", isOrganic = true),
            channel = FakeChannel(id = 11, name = "channel name", isIncent = false),
            partner = FakePartner(id = 22, name = "partner name"),
            sourceId = "source id",
            sourceBundleId = "source bundle id",
            sourcePlacement = "source placement",
            adsetId = "adset id",
            createdAt = Date(CREATED_AT),
            isRedownload = true,
        )
        assertEquals(
            Attribution(
                userType = "user type",
                campaign = Campaign(id = "campaign id", name = "campaign name", type = "campaign type", isOrganic = true),
                channel = Channel(id = 11, name = "channel name", isIncent = false),
                partner = Partner(id = 22, name = "partner name"),
                sourceId = "source id",
                sourceBundleId = "source bundle id",
                sourcePlacement = "source placement",
                adsetId = "adset id",
                createdAt = CREATED_AT,
                isRedownload = true,
            ),
            nativeAttribution.toAttribution(),
        )
    }

    @Test
    fun mapsAnAttributionWithoutTheOptionalFields() {
        val nativeAttribution = FakeAttribution(
            userType = "user type",
            campaign = FakeCampaign(id = "campaign id", name = "campaign name", type = "campaign type", isOrganic = false),
            channel = FakeChannel(id = 11, name = "channel name", isIncent = true),
            partner = FakePartner(id = 22, name = "partner name"),
            sourceId = null,
            sourceBundleId = null,
            sourcePlacement = null,
            adsetId = null,
            createdAt = Date(CREATED_AT),
            isRedownload = true,
        )
        assertEquals(
            Attribution(
                userType = "user type",
                campaign = Campaign(id = "campaign id", name = "campaign name", type = "campaign type", isOrganic = false),
                channel = Channel(id = 11, name = "channel name", isIncent = true),
                partner = Partner(id = 22, name = "partner name"),
                sourceId = null,
                sourceBundleId = null,
                sourcePlacement = null,
                adsetId = null,
                createdAt = CREATED_AT,
                isRedownload = true,
            ),
            nativeAttribution.toAttribution(),
        )
    }

    @Test
    fun mapsTheAdvertiserIdInfo() {
        assertEquals(
            AdvertiserIdInfo(advertiserId = ADVERTISER_ID, isLimitedAdTracking = false),
            FakeAdvertiserIdInfo(advertiserId = ADVERTISER_ID, isLimitedAdTracking = false).toAdvertiserIdInfo(),
        )
        assertEquals(
            AdvertiserIdInfo(advertiserId = null, isLimitedAdTracking = true),
            FakeAdvertiserIdInfo(advertiserId = null, isLimitedAdTracking = true).toAdvertiserIdInfo(),
        )
    }

    private data class FakeAttribution(
        override val userType: String,
        override val campaign: NativeCampaign,
        override val channel: NativeChannel,
        override val partner: NativePartner,
        override val sourceId: String?,
        override val sourceBundleId: String?,
        override val sourcePlacement: String?,
        override val adsetId: String?,
        override val createdAt: Date,
        override val isRedownload: Boolean,
    ) : NativeAttribution

    private data class FakeCampaign(
        override val id: String,
        override val name: String,
        override val type: String,
        override val isOrganic: Boolean,
    ) : NativeCampaign

    private data class FakeChannel(
        override val id: Int,
        override val name: String,
        override val isIncent: Boolean,
    ) : NativeChannel

    private data class FakePartner(
        override val id: Int,
        override val name: String,
    ) : NativePartner

    private data class FakeAdvertiserIdInfo(
        override val advertiserId: String?,
        override val isLimitedAdTracking: Boolean,
    ) : NativeAdvertiserIdInfo

    private companion object {
        const val CREATED_AT = 1_766_311_200_123L
        const val ADVERTISER_ID = "38400000-8cf0-11bd-b23e-10b96e40000d"
    }
}
