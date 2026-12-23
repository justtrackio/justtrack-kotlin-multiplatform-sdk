import Foundation
import JustTrackSDK

/// Objective-C facade over the native advertiser ID info. Kotlin can't see the native `AdvertiserIdInfo`, a Swift protocol.
@objc(JTKAdvertiserIdInfo)
public final class JTKAdvertiserIdInfo: NSObject {
	private let info: AdvertiserIdInfo

	init(_ info: AdvertiserIdInfo) {
		self.info = info
	}

	@objc public var advertiserId: String? { info.advertiserId }
	@objc public var isLimitedAdTracking: Bool { info.isLimitedAdTracking }
}
