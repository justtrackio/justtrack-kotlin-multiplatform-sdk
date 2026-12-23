package io.justtrack.kmp

import io.justtrack.kmp.ads.AdImpression
import io.justtrack.kmp.ads.AdUnit
import io.justtrack.kmp.attribution.AdvertiserIdInfo
import io.justtrack.kmp.config.JusttrackRemoteConfigSettings
import io.justtrack.kmp.exceptions.JustTrackException
import io.justtrack.kmp.exceptions.SdkNotTrackingException
import io.justtrack.kmp.internal.shim.JTKSdk
import kotlinx.cinterop.ObjCClass
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.toKString
import kotlinx.coroutines.test.runTest
import platform.AppTrackingTransparency.ATTrackingManager
import platform.Foundation.NSDate
import platform.Foundation.dateWithTimeIntervalSinceReferenceDate
import platform.StoreKit.SKAdNetwork
import platform.darwin.DISPATCH_QUEUE_PRIORITY_DEFAULT
import platform.darwin.DISPATCH_TIME_FOREVER
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_global_queue
import platform.darwin.dispatch_semaphore_create
import platform.darwin.dispatch_semaphore_signal
import platform.darwin.dispatch_semaphore_wait
import platform.objc.class_getClassMethod
import platform.objc.class_getImageName
import platform.objc.method_getImplementation
import platform.objc.sel_registerName
import platform.posix.Dl_info
import platform.posix.dladdr
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NativeSdkBridgeTest {
    // The common tests run in this process too and need JustTrackSdk without a bridge.
    @AfterTest
    fun resetSdk() {
        JustTrackSdk.bridge = null
    }

    // One test, because the native SDK stays built once the call on the main thread succeeded.
    @Test
    fun initializesOnTheMainThreadOnly() = runTest {
        val failure = assertNotNull(initializeOffTheMainThread())
        assertEquals(JustTrackException::class, failure::class)
        assertEquals("The called method must be called from the main thread only.", failure.message)

        initialize()
        assertFalse(JustTrackSdk.isRunning)
        JustTrackSdk.start()
        assertTrue(JustTrackSdk.isRunning)
        assertTrue(LOWERCASE_UUID.matches(JustTrackSdk.getInstallInstanceId()))
        // A test process can't get tracking authorization, so there is no IDFA.
        assertEquals(AdvertiserIdInfo(null, isLimitedAdTracking = true), JustTrackSdk.getAdvertiserIdInfo())
        JustTrackSdk.stop()
        assertFalse(JustTrackSdk.isRunning)
        assertFailsWith<SdkNotTrackingException> { JustTrackSdk.getAttribution() }
        assertFailsWith<SdkNotTrackingException> { JustTrackSdk.getInstallInstanceId() }
        assertFailsWith<SdkNotTrackingException> { JustTrackSdk.getAdvertiserIdInfo() }
        assertFailsWith<SdkNotTrackingException> { JustTrackSdk.anonymize() }
        assertFailsWith<SdkNotTrackingException> { JustTrackSdk.forwardAdImpression(AdImpression(AdUnit.Banner, "sdk")).await() }
        assertFailsWith<SdkNotTrackingException> { JustTrackSdk.setUserId("user-id") }
        assertEquals(JustTrackException::class, assertFailsWith<JustTrackException> { JustTrackSdk.setUserId("") }::class)

        val remoteConfig = JustTrackSdk.remoteConfig
        assertFailsWith<SdkNotTrackingException> { remoteConfig.fetch() }
        assertFailsWith<SdkNotTrackingException> { remoteConfig.activate(listOf("experiment-id")) }
        assertFailsWith<SdkNotTrackingException> { remoteConfig.fetchAndActivate() }
        remoteConfig.setConfig(JusttrackRemoteConfigSettings(minimumFetchIntervalInSeconds = 3600))
        assertTrue(remoteConfig.getAll().isEmpty())
        assertNull(remoteConfig.getBoolean("unknown"))
        assertNull(remoteConfig.getDouble("unknown"))
        assertNull(remoteConfig.getInt("unknown"))
        assertNull(remoteConfig.getLong("unknown"))
        assertNull(remoteConfig.getString("unknown"))
    }

    @Test
    fun throwsForAServerUrlThatOnlyTheNativeSdkRejects() {
        val options = SdkOptions(API_TOKEN, manualStart = true, loggingEnabled = false, serverUrl = "https://exa mple.com")
        val failure = assertFailsWith<JustTrackException> { createNativeSdkBridge(JustTrackContext(), options) }
        assertEquals(options.invalidServerUrl(null).message, failure.message)
    }

    @Test
    fun passesTheUserIdToTheNativeBuilder() {
        // initialize() rejects an empty user ID before, so only the native builder throws here.
        val options = SdkOptions(API_TOKEN, manualStart = true, loggingEnabled = false, serverUrl = null, userId = "")
        assertFailsWith<JustTrackException> { createNativeSdkBridge(JustTrackContext(), options) }
    }

    @Test
    fun runsTheSwizzles() {
        // The +load methods of the SDK's swizzling categories point these selectors to the SDK's code,
        // which is in the same binary as the shim.
        val justtrackImage = assertNotNull(class_getImageName(JTKSdk.`class`())?.toKString())
        assertEquals(justtrackImage, imageOf(ATTrackingManager.`class`(), "requestTrackingAuthorizationWithCompletionHandler:"))
        assertEquals(justtrackImage, imageOf(SKAdNetwork.`class`(), "updatePostbackConversionValue:completionHandler:"))
    }

    @Test
    fun roundsTheDateToMilliseconds() {
        // NSDate stores seconds since 2001: for this date, seconds since 1970 times 1000 come out as …001.9998.
        assertEquals(1_766_311_200_002L, NSDate.dateWithTimeIntervalSinceReferenceDate(788_004_000.002).toEpochMilliseconds())
    }

    // The reserved domain "invalid" keeps the test's data away from our servers.
    private fun initialize() = JustTrackSdk.initialize(JustTrackContext(), API_TOKEN, manualStart = true, serverUrl = "https://example.invalid")

    private fun initializeOffTheMainThread(): Throwable? {
        var failure: Throwable? = null
        val done = dispatch_semaphore_create(0)
        dispatch_async(dispatch_get_global_queue(DISPATCH_QUEUE_PRIORITY_DEFAULT.toLong(), 0u)) {
            failure = runCatching { initialize() }.exceptionOrNull()
            dispatch_semaphore_signal(done)
        }
        dispatch_semaphore_wait(done, DISPATCH_TIME_FOREVER)
        return failure
    }

    private fun imageOf(objCClass: ObjCClass?, selector: String): String? = memScoped {
        val info = alloc<Dl_info>()
        dladdr(method_getImplementation(class_getClassMethod(objCClass, sel_registerName(selector))), info.ptr)
        info.dli_fname?.toKString()
    }

    private companion object {
        const val API_TOKEN = "prod-test"

        val LOWERCASE_UUID = Regex("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")
    }
}
