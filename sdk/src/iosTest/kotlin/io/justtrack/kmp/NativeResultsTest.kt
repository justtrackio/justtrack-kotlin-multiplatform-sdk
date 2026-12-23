package io.justtrack.kmp

import io.justtrack.kmp.exceptions.JustTrackException
import io.justtrack.kmp.exceptions.SdkNotTrackingException
import io.justtrack.kmp.internal.shim.JTKError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runTest
import platform.Foundation.NSError
import platform.Foundation.NSLocalizedDescriptionKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class NativeResultsTest {
    @Test
    fun returnsTheValue() = runTest {
        lateinit var complete: (String?, NSError?) -> Unit
        val result = async(start = CoroutineStart.UNDISPATCHED) { deferredValue<String> { complete = it }.await() }
        complete("value", null)
        assertEquals("value", result.await())
    }

    @Test
    fun returnsAValueThatCameBeforeTheAwait() = runTest {
        assertEquals("value", deferredValue<String> { it("value", null) }.await())
    }

    @Test
    fun throwsTheNativeErrorAsJustTrackException() {
        val failure = deferredValue<String> { it(null, nativeError("The queue is full.")) }.failure()
        assertEquals(JustTrackException::class, failure::class)
        assertEquals("The queue is full.", failure.message)
    }

    @Test
    fun throwsSdkNotTrackingExceptionWhenTheSdkIsNotRunning() {
        val failure = deferredValue<String> { it(null, JTKError.stopped()) }.failure()
        assertEquals(SdkNotTrackingException::class, failure::class)
        assertEquals("The SDK is not running. Call the start() method first and then retry your request.", failure.message)
    }

    @Test
    fun throwsWhenThereIsNeitherAValueNorAnError() {
        assertEquals(JustTrackException::class, deferredValue<String> { it(null, null) }.failure()::class)
    }

    @Test
    fun keepsTheFirstOutcome() = runTest {
        val result = deferredValue<String> { complete ->
            complete("value", null)
            complete(null, nativeError("The queue is full."))
        }
        assertEquals("value", result.await())
    }

    @Test
    fun completesWithoutAValue() = runTest {
        deferredVoid { it(null) }.await()
    }

    @Test
    fun throwsTheNativeErrorWithoutAValue() {
        val failure = deferredVoid { it(JTKError.stopped()) }.failure()
        assertEquals(SdkNotTrackingException::class, failure::class)
    }

    @Test
    fun cancelsTheWaiting() = runTest {
        val result = async(start = CoroutineStart.UNDISPATCHED) { deferredValue<String> { }.await() }
        result.cancel()
        assertFailsWith<CancellationException> { result.await() }
    }

    @Test
    fun dropsAValueThatComesAfterTheCancel() = runTest {
        lateinit var complete: (String?, NSError?) -> Unit
        val result = async(start = CoroutineStart.UNDISPATCHED) { deferredValue<String> { complete = it }.await() }
        result.cancel()
        result.join()
        complete("value", null)
        assertTrue(result.isCancelled)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun Deferred<*>.failure(): Throwable = assertNotNull(getCompletionExceptionOrNull())

    private fun nativeError(message: String): NSError =
        NSError.errorWithDomain("io.justtrack.kmp.test", 1, mapOf<Any?, Any>(NSLocalizedDescriptionKey to message))
}
