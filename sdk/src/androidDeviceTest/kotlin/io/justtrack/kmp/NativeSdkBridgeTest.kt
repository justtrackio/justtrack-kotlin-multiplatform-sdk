package io.justtrack.kmp

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import io.justtrack.JustTrack
import io.justtrack.exceptions.InvalidFieldException
import io.justtrack.kmp.ads.AdImpression
import io.justtrack.kmp.ads.AdUnit
import io.justtrack.kmp.config.JusttrackRemoteConfigSettings
import io.justtrack.kmp.exceptions.JustTrackException
import io.justtrack.kmp.exceptions.SdkNotTrackingException
import kotlinx.coroutines.test.runTest
import java.net.MalformedURLException
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@Suppress("TooManyFunctions") // One test per API call.
class NativeSdkBridgeTest {
    private val context = JustTrackContext(ApplicationProvider.getApplicationContext<Application>())

    // The common tests run in this process too and need JustTrackSdk without a bridge.
    @AfterTest
    fun resetSdk() {
        JustTrackSdk.bridge = null
    }

    @Test
    fun startsTheNativeSdkUnlessManualStart() {
        val options = SdkOptions(API_TOKEN, manualStart = true, loggingEnabled = false, serverUrl = SERVER_URL)
        assertFalse(createNativeSdkBridge(context, options).isRunning)
        // Otherwise initialize() gets this SDK instead of building one.
        JustTrack.getInstance()?.shutdown()

        JustTrackSdk.initialize(context, API_TOKEN, serverUrl = SERVER_URL)
        assertTrue(JustTrackSdk.isRunning)
        JustTrackSdk.stop()
        assertFalse(JustTrackSdk.isRunning)
        JustTrackSdk.start()
        assertTrue(JustTrackSdk.isRunning)
    }

    @Test
    fun throwsForAServerUrlThatOnlyTheNativeSdkRejects() {
        val options = SdkOptions(API_TOKEN, manualStart = true, loggingEnabled = false, serverUrl = "https://example.com:port")
        val failure = assertFailsWith<JustTrackException> { createNativeSdkBridge(context, options) }
        assertEquals(options.invalidServerUrl(null).message, failure.message)
        assertIs<MalformedURLException>(failure.cause)
    }

    @Test
    fun passesTheUserIdToTheNativeBuilder() {
        // initialize() rejects an empty user ID before, so only the native builder throws here.
        val options = SdkOptions(API_TOKEN, manualStart = true, loggingEnabled = false, serverUrl = SERVER_URL, userId = "")
        assertFailsWith<InvalidFieldException> { createNativeSdkBridge(context, options) }
    }

    @Test
    fun getAttributionFailsWhileTheNativeSdkIsStopped() = runTest {
        val bridge = createNativeSdkBridge(context, SdkOptions(API_TOKEN, manualStart = true, loggingEnabled = false, serverUrl = SERVER_URL))
        bridge.stop()
        assertFailsWith<SdkNotTrackingException> { bridge.getAttribution() }
    }

    @Test
    fun getsTheInstallInstanceIdAndTheAdvertiserIdInfoWhileTheNativeSdkRuns() = runTest {
        val bridge = createNativeSdkBridge(context, SdkOptions(API_TOKEN, manualStart = true, loggingEnabled = false, serverUrl = SERVER_URL))
        bridge.start()
        assertTrue(LOWERCASE_UUID.matches(bridge.getInstallInstanceId()))
        bridge.getAdvertiserIdInfo().advertiserId?.let { assertTrue(LOWERCASE_UUID.matches(it), it) }
        bridge.stop()
    }

    @Test
    fun getInstallInstanceIdFailsWhileTheNativeSdkIsStopped() = runTest {
        val bridge = createNativeSdkBridge(context, SdkOptions(API_TOKEN, manualStart = true, loggingEnabled = false, serverUrl = SERVER_URL))
        bridge.stop()
        assertFailsWith<SdkNotTrackingException> { bridge.getInstallInstanceId() }
    }

    @Test
    fun getAdvertiserIdInfoFailsWhileTheNativeSdkIsStopped() = runTest {
        val bridge = createNativeSdkBridge(context, SdkOptions(API_TOKEN, manualStart = true, loggingEnabled = false, serverUrl = SERVER_URL))
        bridge.stop()
        assertFailsWith<SdkNotTrackingException> { bridge.getAdvertiserIdInfo() }
    }

    @Test
    fun anonymizeFailsWhileTheNativeSdkIsStopped() = runTest {
        val bridge = createNativeSdkBridge(context, SdkOptions(API_TOKEN, manualStart = true, loggingEnabled = false, serverUrl = SERVER_URL))
        bridge.stop()
        assertFailsWith<SdkNotTrackingException> { bridge.anonymize().await() }
    }

    @Test
    fun forwardAdImpressionFailsWhileTheNativeSdkIsStopped() = runTest {
        val bridge = createNativeSdkBridge(context, SdkOptions(API_TOKEN, manualStart = true, loggingEnabled = false, serverUrl = SERVER_URL))
        bridge.stop()
        assertFailsWith<SdkNotTrackingException> { bridge.forwardAdImpression(AdImpression(AdUnit.Banner, "sdk")).await() }
    }

    @Test
    fun remoteConfigFailsWhileTheNativeSdkIsStoppedButReads() = runTest {
        val bridge = createNativeSdkBridge(context, SdkOptions(API_TOKEN, manualStart = true, loggingEnabled = false, serverUrl = SERVER_URL))
        bridge.stop()
        val remoteConfig = bridge.remoteConfig
        assertFailsWith<SdkNotTrackingException> { remoteConfig.fetch().await() }
        assertFailsWith<SdkNotTrackingException> { remoteConfig.activate(listOf("experiment-id")).await() }
        assertFailsWith<SdkNotTrackingException> { remoteConfig.fetchAndActivate().await() }
        remoteConfig.setConfig(JusttrackRemoteConfigSettings(minimumFetchIntervalInSeconds = 3600))
        assertTrue(remoteConfig.getAll().isEmpty())
        assertNull(remoteConfig.getBoolean("unknown"))
        assertNull(remoteConfig.getDouble("unknown"))
        assertNull(remoteConfig.getInt("unknown"))
        assertNull(remoteConfig.getLong("unknown"))
        assertNull(remoteConfig.getString("unknown"))
    }

    @Test
    fun setUserIdFailsWhileTheNativeSdkIsStopped() = runTest {
        val bridge = createNativeSdkBridge(context, SdkOptions(API_TOKEN, manualStart = true, loggingEnabled = false, serverUrl = SERVER_URL))
        bridge.stop()
        assertFailsWith<SdkNotTrackingException> { bridge.setUserId("user-id").await() }
    }

    @Test
    fun setUserIdFailsForAnInvalidUserIdWhileTheNativeSdkRuns() = runTest {
        val bridge = createNativeSdkBridge(context, SdkOptions(API_TOKEN, manualStart = true, loggingEnabled = false, serverUrl = SERVER_URL))
        bridge.start()
        val failure = assertFailsWith<JustTrackException> { bridge.setUserId("").await() }
        assertIs<InvalidFieldException>(failure.cause)
        bridge.stop()
    }

    @Test
    fun allowsTrackingWithoutInitialize() = runTest {
        assertTrue(JustTrackSdk.requestTrackingAuthorization())
    }

    private companion object {
        const val API_TOKEN = "test-token"

        // The reserved domain "invalid" keeps the test's data away from our servers.
        const val SERVER_URL = "https://example.invalid"

        val LOWERCASE_UUID = Regex("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")
    }
}
