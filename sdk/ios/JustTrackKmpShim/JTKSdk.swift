import Foundation
import JustTrackSDK

/// Objective-C facade over the native SDK, because Kotlin/Native can only call Objective-C.
@objc(JTKSdk)
public final class JTKSdk: NSObject {
	// The native SDK only keeps a weak reference to itself, so this one keeps it running.
	private let sdk: JustTrackSdk

	private init(sdk: JustTrackSdk) {
		self.sdk = sdk
	}

	/// Builds the native SDK, or gets the one that already exists, running or not, and ignores the options.
	/// Throws the native error, for example when `serverUrl` isn't a URL or when not called on the main thread.
	@objc public static func initialize(
		apiToken: String,
		manualStart: Bool,
		loggingEnabled: Bool,
		serverUrl: String?,
		userId: String?
	) throws -> JTKSdk {
		var builder = JustTrackSdkBuilder(apiToken: apiToken)
			.set(manualStart: manualStart)
			.set(isLoggingEnabled: loggingEnabled)
		if let serverUrl {
			builder = try builder.set(serverUrl: serverUrl)
		}
		if let userId {
			builder = try builder.set(userId: userId)
		}
		return JTKSdk(sdk: try builder.build())
	}

	@objc public func isRunning() -> Bool {
		sdk.isRunning()
	}

	@objc public func start() {
		sdk.start()
	}

	@objc public func stop() {
		sdk.stop()
	}

	/// Tracks a new native event with these fields. `unit` is the raw value of the native `Unit`.
	@objc public func track(
		name: String,
		dimensions: [String: String],
		value: Double,
		unit: String?,
		currency: String?,
		completion: @escaping (Error?) -> Void
	) {
		let event = AppEvent(
			name: name,
			dimensions: dimensions,
			value: value,
			unit: unit.flatMap(JustTrackSDK.Unit.init(rawValue:)),
			currency: currency
		)
		sdk.track(event: event).observe(completion: completion)
	}

	/// Forwards a new native ad impression with these fields. It has a revenue of `revenue` in `currency` when `currency`
	/// isn't nil.
	@objc public func forwardAdImpression(
		unit: String,
		sdkName: String,
		network: String?,
		placement: String?,
		testGroup: String?,
		segmentName: String?,
		instanceName: String?,
		bundleId: String?,
		revenue: Double,
		currency: String?,
		completion: @escaping (Error?) -> Void
	) {
		let adImpression = AdImpression(unit: unit, sdkName: sdkName)
			.set(network: network)
			.set(placement: placement)
			.set(testGroup: testGroup)
			.set(segmentName: segmentName)
			.set(instanceName: instanceName)
			.set(bundleId: bundleId)
			.set(revenue: currency.map { Money(value: revenue, currency: $0) })
		sdk.forward(adImpression: adImpression).observe(completion: completion)
	}

	@objc public func setGlobalDimension0(_ value: String?) {
		sdk.set(globalDimension0: value)
	}

	@objc public func setGlobalDimension1(_ value: String?) {
		sdk.set(globalDimension1: value)
	}

	@objc public func setGlobalDimension2(_ value: String?) {
		sdk.set(globalDimension2: value)
	}

	@objc public func getAttribution(completion: @escaping (JTKAttribution?, Error?) -> Void) {
		sdk.attribution.observe(completion: { attribution, error in
			completion(attribution.map(JTKAttribution.init), error)
		})
	}

	@objc public func getInstallInstanceId(completion: @escaping (String?, Error?) -> Void) {
		sdk.getInstallInstanceId().observe(completion: completion)
	}

	@objc public func getAdvertiserIdInfo(completion: @escaping (JTKAdvertiserIdInfo?, Error?) -> Void) {
		sdk.getAdvertiserIdInfo().observe(completion: { info, error in
			completion(info.map(JTKAdvertiserIdInfo.init), error)
		})
	}

	@objc public func anonymize(completion: @escaping (Error?) -> Void) {
		sdk.anonymize().observe(completion: completion)
	}

	@objc public func setUserId(_ userId: String, completion: @escaping (Error?) -> Void) {
		sdk.set(userId: userId).observe(completion: completion)
	}

	@objc public func fetchRemoteConfig(completion: @escaping (Error?) -> Void) {
		sdk.remoteConfig.fetch(completion: completion)
	}

	@objc public func activateRemoteConfig(experimentIds: [String], completion: @escaping (Error?) -> Void) {
		sdk.remoteConfig.activate(experimentIds: experimentIds, completion: completion)
	}

	@objc public func fetchAndActivateRemoteConfig(completion: @escaping (Error?) -> Void) {
		sdk.remoteConfig.fetchAndActivate(completion: completion)
	}

	@objc public func setRemoteConfig(minimumFetchIntervalInSeconds: Int64) {
		sdk.remoteConfig.setConfig(JusttrackRemoteConfigSettings(minFetchIntervalInSec: TimeInterval(minimumFetchIntervalInSeconds)))
	}

	@objc public func remoteConfigAssignments() -> [JTKAssignment] {
		sdk.remoteConfig.allAssignments.map(JTKAssignment.init)
	}

	@objc public func remoteConfigBool(configKey: String) -> NSNumber? {
		sdk.remoteConfig.getBool(configKey: configKey).map(NSNumber.init(value:))
	}

	@objc public func remoteConfigDouble(configKey: String) -> NSNumber? {
		sdk.remoteConfig.getDouble(configKey: configKey).map(NSNumber.init(value:))
	}

	/// The native `Int` has 64 bits on every device the SDK supports.
	@objc public func remoteConfigInt(configKey: String) -> NSNumber? {
		sdk.remoteConfig.getInt(configKey: configKey).map(NSNumber.init(value:))
	}

	@objc public func remoteConfigString(configKey: String) -> String? {
		sdk.remoteConfig.getString(configKey: configKey)
	}

	/// Calls the native method on the main thread, because it reads `UIApplication.applicationState`. Works without an
	/// SDK. The completion can run on any thread.
	@objc public static func requestTrackingAuthorization(completion: @escaping (Bool) -> Void) {
		DispatchQueue.main.async {
			JustTrack.requestTrackingAuthorization(completion)
		}
	}
}
