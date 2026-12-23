import JustTrackSDK

extension Future where Value == Void {
	/// Passes the outcome to a completion block for Kotlin: nil on success, otherwise the native error unchanged.
	func observe(completion: @escaping (Error?) -> Void) {
		observe(using: { result in
			switch result {
			case .success:
				completion(nil)
			case let .failure(error):
				completion(error)
			}
		})
	}
}

extension Future {
	/// Passes the outcome to a completion block for Kotlin: the value, or the native error unchanged.
	func observe(completion: @escaping (Value?, Error?) -> Void) {
		observe(using: { result in
			switch result {
			case let .success(value):
				completion(value, nil)
			case let .failure(error):
				completion(nil, error)
			}
		})
	}
}
