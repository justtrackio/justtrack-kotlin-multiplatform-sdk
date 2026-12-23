package io.justtrack.kmp

import io.justtrack.kmp.ads.AdImpression
import io.justtrack.kmp.ads.AdUnit
import io.justtrack.kmp.events.Money
import io.justtrack.kmp.exceptions.JustTrackException
import io.justtrack.kmp.exceptions.SdkNotTrackingException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

class JustTrackSdkTest {
    private val sdk = JustTrackSdk
    private val bridge = FakeNativeSdkBridge()
    private val builtWith = mutableListOf<SdkOptions>()
    private val bridgeFactory = NativeSdkBridgeFactory { options ->
        builtWith += options
        bridge
    }

    @AfterTest
    fun resetSdk() {
        sdk.bridge = null
    }

    @Test
    fun rejectsAnEmptyApiToken() {
        val failure = assertFailsWith<JustTrackException> { sdk.initialize(OPTIONS.copy(apiToken = ""), bridgeFactory) }
        assertEquals("The API token must not be empty.", failure.message)
        assertTrue(builtWith.isEmpty())
    }

    @Test
    fun rejectsAServerUrlWithoutHttp() {
        listOf("", "example.com", "ftp://example.com", "https:example.com", " https://example.com").forEach { serverUrl ->
            val failure = assertFailsWith<JustTrackException>(serverUrl) {
                sdk.initialize(OPTIONS.copy(serverUrl = serverUrl), bridgeFactory)
            }
            assertEquals("The server URL \"$serverUrl\" is invalid. It must be a URL that starts with http:// or https://.", failure.message)
        }
        assertTrue(builtWith.isEmpty())
    }

    @Test
    fun rejectsAnInvalidUserId() {
        listOf("", "u".repeat(4096), "user\u001F", "user\u007F", "üser", "user\uD83D\uDE00").forEach { userId ->
            val failure = assertFailsWith<JustTrackException>(userId) { sdk.initialize(OPTIONS.copy(userId = userId), bridgeFactory) }
            assertEquals("The user ID must be 1 to 4095 printable ASCII characters (U+0020 to U+007E).", failure.message)
        }
        assertTrue(builtWith.isEmpty())
    }

    @Test
    fun passesValidOptionsOnUnchanged() {
        listOf(
            OPTIONS,
            SdkOptions(" prod-token\n", manualStart = false, loggingEnabled = true, serverUrl = "http://example.com/ "),
            OPTIONS.copy(serverUrl = "HTTPS://example.com"),
            OPTIONS.copy(userId = " ~".padEnd(4095, 'u')),
        ).forEach { options ->
            sdk.initialize(options, bridgeFactory)
            assertEquals(options, builtWith.last())
            resetSdk()
        }
    }

    @Test
    fun keepsTheFirstSdkAndItsOptions() {
        sdk.initialize(OPTIONS, bridgeFactory)
        sdk.start()
        sdk.initialize(OPTIONS.copy(apiToken = "other-token"), bridgeFactory)
        sdk.initialize(OPTIONS.copy(apiToken = ""), bridgeFactory)
        assertEquals(listOf(OPTIONS), builtWith)
        assertTrue(sdk.isRunning)
    }

    @Test
    fun canInitializeAgainAfterAFailure() {
        val nativeFailure = JustTrackException("The native SDK can't be built.", null)
        assertSame(nativeFailure, assertFailsWith<JustTrackException> { sdk.initialize(OPTIONS) { throw nativeFailure } })
        sdk.initialize(OPTIONS, bridgeFactory)
        sdk.start()
        assertTrue(sdk.isRunning)
    }

    @Test
    fun doesNothingBeforeInitialize() {
        sdk.start()
        assertFalse(sdk.isRunning)
        sdk.stop()
        sdk.setGlobalDimension0("value")
        sdk.setGlobalDimension1("value")
        sdk.setGlobalDimension2("value")
        sdk.initialize(OPTIONS, bridgeFactory)
        assertFalse(sdk.isRunning)
        assertTrue(bridge.globalDimensions.isEmpty())
    }

    @Test
    fun trackFailsBeforeInitialize() = runTest {
        val result = sdk.track(AppEvent("event"))
        val failure = assertFailsWith<SdkNotTrackingException> { result.await() }
        assertEquals("The SDK isn't initialized.", failure.message)
    }

    @Test
    fun startsAndStopsTheNativeSdk() {
        sdk.initialize(OPTIONS, bridgeFactory)
        sdk.start()
        assertTrue(bridge.isRunning)
        assertTrue(sdk.isRunning)
        sdk.stop()
        assertFalse(bridge.isRunning)
        assertFalse(sdk.isRunning)
    }

    @Test
    fun tracksTheEventAndReturnsTheNativeResult() = runTest {
        sdk.initialize(OPTIONS, bridgeFactory)
        val nativeFailure = JustTrackException("The event is invalid.", null)
        bridge.trackingResult = CompletableDeferred<Nothing>().apply { completeExceptionally(nativeFailure) }
        val event = AppEvent("event")

        val result = sdk.track(event)
        assertSame(event, bridge.trackedEvents.single())
        // await() can throw a copy with this call's stack trace, so compare the message.
        assertEquals(nativeFailure.message, assertFailsWith<JustTrackException> { result.await() }.message)
    }

    @Test
    fun forwardAdImpressionFailsBeforeInitialize() = runTest {
        val result = sdk.forwardAdImpression(AdImpression(AdUnit.Banner, "sdk"))
        val failure = assertFailsWith<SdkNotTrackingException> { result.await() }
        assertEquals("The SDK isn't initialized.", failure.message)
    }

    @Test
    fun forwardsTheAdImpressionAndReturnsTheNativeResult() = runTest {
        sdk.initialize(OPTIONS, bridgeFactory)
        val nativeFailure = JustTrackException("The ad impression is invalid.", null)
        bridge.adImpressionResult = CompletableDeferred<Nothing>().apply { completeExceptionally(nativeFailure) }
        val adImpression = AdImpression(AdUnit.RewardedInterstitial, "sdk", network = "network", revenue = Money(0.01, "USD"))

        val result = sdk.forwardAdImpression(adImpression)
        assertSame(adImpression, bridge.forwardedAdImpressions.single())
        // await() can throw a copy with this call's stack trace, so compare the message.
        assertEquals(nativeFailure.message, assertFailsWith<JustTrackException> { result.await() }.message)
    }

    @Test
    fun setsTheGlobalDimensions() {
        sdk.initialize(OPTIONS, bridgeFactory)
        sdk.setGlobalDimension0("value 0")
        sdk.setGlobalDimension1(null)
        sdk.setGlobalDimension2("value 2")
        assertEquals(mapOf(0 to "value 0", 1 to null, 2 to "value 2"), bridge.globalDimensions)
    }

    @Test
    fun getAttributionFailsBeforeInitialize() = runTest {
        val failure = assertFailsWith<SdkNotTrackingException> { sdk.getAttribution() }
        assertEquals("The SDK isn't initialized.", failure.message)
    }

    @Test
    fun returnsTheNativeAttribution() = runTest {
        sdk.initialize(OPTIONS, bridgeFactory)
        assertSame(bridge.attribution, sdk.getAttribution())
    }

    @Test
    fun getInstallInstanceIdFailsBeforeInitialize() = runTest {
        val failure = assertFailsWith<SdkNotTrackingException> { sdk.getInstallInstanceId() }
        assertEquals("The SDK isn't initialized.", failure.message)
    }

    @Test
    fun returnsTheNativeInstallInstanceId() = runTest {
        sdk.initialize(OPTIONS, bridgeFactory)
        assertEquals(bridge.installInstanceId, sdk.getInstallInstanceId())
    }

    @Test
    fun getAdvertiserIdInfoFailsBeforeInitialize() = runTest {
        val failure = assertFailsWith<SdkNotTrackingException> { sdk.getAdvertiserIdInfo() }
        assertEquals("The SDK isn't initialized.", failure.message)
    }

    @Test
    fun returnsTheNativeAdvertiserIdInfo() = runTest {
        sdk.initialize(OPTIONS, bridgeFactory)
        assertSame(bridge.advertiserIdInfo, sdk.getAdvertiserIdInfo())
    }

    @Test
    fun anonymizeFailsBeforeInitialize() = runTest {
        val failure = assertFailsWith<SdkNotTrackingException> { sdk.anonymize() }
        assertEquals("The SDK isn't initialized.", failure.message)
    }

    @Test
    fun anonymizeReturnsTheNativeResult() = runTest {
        sdk.initialize(OPTIONS, bridgeFactory)
        sdk.anonymize()
        val nativeFailure = SdkNotTrackingException("The SDK isn't running.", null)
        bridge.anonymizeResult = CompletableDeferred<Nothing>().apply { completeExceptionally(nativeFailure) }

        // await() can throw a copy with this call's stack trace, so compare the message.
        assertEquals(nativeFailure.message, assertFailsWith<SdkNotTrackingException> { sdk.anonymize() }.message)
        assertEquals(2, bridge.anonymizeCalls)
    }

    @Test
    fun setUserIdFailsBeforeInitialize() = runTest {
        val failure = assertFailsWith<SdkNotTrackingException> { sdk.setUserId("user-id") }
        assertEquals("The SDK isn't initialized.", failure.message)
    }

    @Test
    fun setUserIdReturnsTheNativeResult() = runTest {
        sdk.initialize(OPTIONS, bridgeFactory)
        sdk.setUserId("user-id")
        val nativeFailure = JustTrackException("The user ID is invalid.", null)
        bridge.userIdResult = CompletableDeferred<Nothing>().apply { completeExceptionally(nativeFailure) }

        // await() can throw a copy with this call's stack trace, so compare the message.
        assertEquals(nativeFailure.message, assertFailsWith<JustTrackException> { sdk.setUserId("") }.message)
        assertEquals(listOf("user-id", ""), bridge.userIds)
    }

    private companion object {
        val OPTIONS = SdkOptions("prod-token", manualStart = true, loggingEnabled = false, serverUrl = null)
    }
}
