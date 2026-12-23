package io.justtrack.kmp

import io.justtrack.AsyncFuture
import io.justtrack.Callback
import io.justtrack.kmp.exceptions.JustTrackException
import io.justtrack.kmp.exceptions.SdkNotTrackingException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.test.runTest
import java.util.concurrent.CancellationException
import java.util.concurrent.ExecutionException
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlin.test.fail
import io.justtrack.exceptions.SdkNotTrackingException as NativeSdkNotTrackingException

class NativeResultsTest {
    @Test
    fun returnsTheResult() = runTest {
        val future = FakeFuture<String>()
        val result = async(start = CoroutineStart.UNDISPATCHED) { future.asDeferred().await() }
        future.callback.resolve("value")
        assertEquals("value", result.await())
    }

    @Test
    fun returnsAResultThatCameBeforeTheAwait() = runTest {
        assertEquals("value", FakeFuture(Result.success("value")).asDeferred().await())
    }

    @Test
    fun throwsTheNativeErrorAsJustTrackException() {
        val nativeError = IllegalStateException("The queue has been shut down")
        listOf(nativeError, ExecutionException(nativeError), ExecutionException(ExecutionException(nativeError))).forEach {
            val failure = FakeFuture<String>(Result.failure(it)).asDeferred().failure()
            assertEquals(JustTrackException::class, failure::class)
            assertEquals(nativeError.message, failure.message)
            assertSame(nativeError, failure.cause)
        }
    }

    @Test
    fun throwsSdkNotTrackingExceptionWhenTheSdkIsNotRunning() {
        val nativeError = NativeSdkNotTrackingException()
        val failure = FakeFuture<String>(Result.failure(ExecutionException(nativeError))).asDeferred().failure()
        assertEquals(SdkNotTrackingException::class, failure::class)
        assertEquals(nativeError.message, failure.message)
        assertSame(nativeError, failure.cause)
    }

    @Test
    fun throwsANativeCancellationAsJustTrackException() = runTest {
        val result = FakeFuture<String>(Result.failure(CancellationException("Task was cancelled."))).asDeferred()
        assertFailsWith<JustTrackException> { result.await() }
    }

    @Test
    fun cancelsTheWaitingButNotTheNativeFuture() = runTest {
        val future = FakeFuture<String>()
        val result = async(start = CoroutineStart.UNDISPATCHED) { future.asDeferred().await() }
        result.cancel()
        assertFailsWith<CancellationException> { result.await() }
        assertFalse(future.cancelled)
    }

    @Test
    fun dropsAResultThatComesAfterTheCancel() = runTest {
        val future = FakeFuture<String>()
        val result = async(start = CoroutineStart.UNDISPATCHED) { future.asDeferred().await() }
        result.cancel()
        result.join()
        future.callback.resolve("value")
        assertTrue(result.isCancelled)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun Deferred<*>.failure(): Throwable = assertNotNull(getCompletionExceptionOrNull())

    /** Calls back at registration when [settled] is given, like a native future that is already done. */
    private class FakeFuture<T>(private val settled: Result<T>? = null) : AsyncFuture<T> {
        lateinit var callback: Callback<T>
        var cancelled = false

        override fun registerCallback(callback: Callback<T>) {
            this.callback = callback
            settled?.fold(callback::resolve, callback::reject)
        }

        override fun cancel(mayInterruptIfRunning: Boolean): Boolean {
            cancelled = true
            return false
        }

        override fun isCancelled(): Boolean = fail("Only registerCallback may read the outcome.")

        override fun isDone(): Boolean = fail("Only registerCallback may read the outcome.")

        override fun get(): T = fail("Only registerCallback may read the outcome.")

        override fun get(timeout: Long, unit: TimeUnit): T = fail("Only registerCallback may read the outcome.")

        override suspend fun await(): T = fail("Only registerCallback may read the outcome.")

        override suspend fun awaitOrNull(timeout: Long, timeUnit: TimeUnit): T? = fail("Only registerCallback may read the outcome.")
    }
}
