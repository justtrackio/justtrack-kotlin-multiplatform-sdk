package io.justtrack.kmp.config

import io.justtrack.kmp.FakeNativeSdkBridge
import io.justtrack.kmp.JustTrackSdk
import io.justtrack.kmp.SdkOptions
import io.justtrack.kmp.exceptions.JustTrackException
import io.justtrack.kmp.exceptions.SdkNotTrackingException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class RemoteConfigTest {
    private val remoteConfig = JustTrackSdk.remoteConfig
    private val bridge = FakeNativeSdkBridge()
    private val nativeRemoteConfig = bridge.remoteConfig

    @AfterTest
    fun resetSdk() {
        JustTrackSdk.bridge = null
    }

    @Test
    fun suspendCallsFailBeforeInitialize() = runTest {
        suspendCalls().forEach { (name, call) ->
            val failure = assertFailsWith<SdkNotTrackingException>(name) { call() }
            assertEquals("The SDK isn't initialized.", failure.message, name)
        }
    }

    @Test
    fun readsNothingAndSetsNothingBeforeInitialize() {
        remoteConfig.setConfig(JusttrackRemoteConfigSettings(minimumFetchIntervalInSeconds = 60))
        assertTrue(remoteConfig.getAll().isEmpty())
        assertNull(remoteConfig.getBoolean("key"))
        assertNull(remoteConfig.getDouble("key"))
        assertNull(remoteConfig.getInt("key"))
        assertNull(remoteConfig.getLong("key"))
        assertNull(remoteConfig.getString("key"))

        initialize()
        assertNull(nativeRemoteConfig.settings)
    }

    @Test
    fun passesTheCallsToTheNativeSdk() = runTest {
        initialize()
        remoteConfig.fetch()
        remoteConfig.activate(listOf("experiment-1", "experiment-2"))
        remoteConfig.fetchAndActivate()
        assertEquals(listOf("fetch()", "activate([experiment-1, experiment-2])", "fetchAndActivate()"), nativeRemoteConfig.calls)

        val settings = JusttrackRemoteConfigSettings(minimumFetchIntervalInSeconds = 60)
        remoteConfig.setConfig(settings)
        assertSame(settings, nativeRemoteConfig.settings)
    }

    @Test
    fun suspendCallsFailWithTheNativeError() = runTest {
        initialize()
        val nativeFailure = JustTrackException("The request failed.", null)
        nativeRemoteConfig.result = CompletableDeferred<Nothing>().apply { completeExceptionally(nativeFailure) }

        suspendCalls().forEach { (name, call) ->
            // await() can throw a copy with this call's stack trace, so compare the message.
            assertEquals(nativeFailure.message, assertFailsWith<JustTrackException>(name) { call() }.message, name)
        }
    }

    @Test
    fun returnsTheNativeValues() {
        initialize()
        assertSame(nativeRemoteConfig.assignments, remoteConfig.getAll())
        assertEquals(true, remoteConfig.getBoolean("key"))
        assertEquals(42.5, remoteConfig.getDouble("key"))
        assertEquals(42, remoteConfig.getInt("key"))
        assertEquals(4_200_000_000L, remoteConfig.getLong("key"))
        assertEquals("42", remoteConfig.getString("key"))
        assertNull(remoteConfig.getString("other-key"))
    }

    private fun initialize() {
        JustTrackSdk.initialize(SdkOptions("prod-token", manualStart = true, loggingEnabled = false, serverUrl = null)) { bridge }
    }

    private fun suspendCalls() = mapOf<String, suspend () -> Unit>(
        "fetch" to remoteConfig::fetch,
        "activate" to { remoteConfig.activate(listOf("experiment-id")) },
        "fetchAndActivate" to remoteConfig::fetchAndActivate,
    )
}
