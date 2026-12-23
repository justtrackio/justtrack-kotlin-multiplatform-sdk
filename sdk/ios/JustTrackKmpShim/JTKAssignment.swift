import Foundation
import JustTrackSDK

/// Objective-C facade over the native `JusttrackExperimentAssignment`, a Swift class that Kotlin can't see.
@objc(JTKAssignment)
public final class JTKAssignment: NSObject {
	@objc public let configKey: String
	@objc public let configValue: String
	@objc public let experimentId: String
	@objc public let isPending: Bool

	init(_ assignment: JusttrackExperimentAssignment) {
		configKey = assignment.configKey
		configValue = assignment.configValue
		experimentId = assignment.experimentId
		isPending = assignment.isPending
	}
}
