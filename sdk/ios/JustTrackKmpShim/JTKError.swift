import Foundation
import JustTrackSDK

/// Objective-C facade over the `JustTrackError` cases that Kotlin tells apart. Shim methods pass native errors on
/// unchanged, so they match these.
@objc(JTKError)
public final class JTKError: NSObject {
	/// The error of a native SDK that isn't running.
	@objc public static let stopped: NSError = JustTrackError.stopped as NSError
}
