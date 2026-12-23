import Foundation
import JustTrackSDK

/// Objective-C facade over the native attribution, with the fields of its campaign, channel and partner.
/// Kotlin can't see the native `AttributionResponse`, a Swift protocol. Typed properties instead of an
/// `NSDictionary` of the fields, so the Kotlin mapping needs no casts.
@objc(JTKAttribution)
public final class JTKAttribution: NSObject {
	private let attribution: AttributionResponse

	init(_ attribution: AttributionResponse) {
		self.attribution = attribution
	}

	@objc public var userType: String { attribution.userType }
	@objc public var campaignId: String { attribution.campaign.id }
	@objc public var campaignName: String { attribution.campaign.name }
	@objc public var campaignType: String { attribution.campaign.type }
	@objc public var campaignIsOrganic: Bool { attribution.campaign.isOrganic }
	@objc public var channelId: Int { attribution.channel.id }
	@objc public var channelName: String { attribution.channel.name }
	@objc public var channelIsIncent: Bool { attribution.channel.isIncent }
	@objc public var partnerId: Int { attribution.partner.id }
	@objc public var partnerName: String { attribution.partner.name }
	@objc public var sourceId: String? { attribution.sourceId }
	@objc public var sourceBundleId: String? { attribution.sourceBundleId }
	@objc public var sourcePlacement: String? { attribution.sourcePlacement }
	@objc public var adsetId: String? { attribution.adsetId }
	@objc public var createdAt: Date { attribution.createdAt }
	@objc public var isRedownload: Bool { attribution.isRedownload }
}
