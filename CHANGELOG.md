# Changelog

## Version 1.0.0 (Dec 22, 2026)

- Added `JustTrackSdk` with `initialize()`, `start()`, `stop()` and `isRunning`.
- Added `track()` for custom events (`AppEvent`) and the predefined events `JtAdEvent`, `JtLoginEvent`, `JtProgressionEvent`, `JtPurchaseEvent` and `JtResourceEvent`.
- Added `setGlobalDimension0()` to `setGlobalDimension2()`.
- Added `getAttribution()`, which returns the user's `Attribution` with its `Campaign`, `Channel` and `Partner`.
- Added `getInstallInstanceId()`, which returns the ID of this app install, and `getAdvertiserIdInfo()`, which returns the advertiser ID and whether ad tracking is limited as `AdvertiserIdInfo`.
- Added `anonymize()` and `requestTrackingAuthorization()`.
- Added `forwardAdImpression()` with `AdImpression` and `AdUnit`, to report ad revenue.
- Added `JustTrackSdk.remoteConfig` to fetch and activate the user's A/B test assignments and read their values.
- Added `setUserId()` and the `userId` option of `initialize()`, to send your own ID for the user.
- Uses Android native SDK 8.0.0.
- Uses iOS native SDK 8.0.0.
