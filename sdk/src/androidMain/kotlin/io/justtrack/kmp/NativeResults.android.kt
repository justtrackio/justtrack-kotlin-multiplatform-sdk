package io.justtrack.kmp

import io.justtrack.AsyncFuture
import io.justtrack.Callback
import io.justtrack.kmp.exceptions.JustTrackException
import io.justtrack.kmp.exceptions.SdkNotTrackingException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Deferred
import java.util.concurrent.ExecutionException
import io.justtrack.exceptions.SdkNotTrackingException as NativeSdkNotTrackingException

/**
 * The native future's outcome, with native errors as [JustTrackException].
 *
 * Takes the outcome from [AsyncFuture.registerCallback], because a coroutine that waits in the native `await()` can't
 * be cancelled. Cancelling a coroutine that waits for this result only stops the waiting. The native future goes on,
 * because the native SDK waits for some of these futures itself, for example the advertiser ID.
 */
internal fun <T> AsyncFuture<T>.asDeferred(): Deferred<T> {
    val result = CompletableDeferred<T>()
    registerCallback(
        object : Callback<T> {
            override fun resolve(response: T) {
                result.complete(response)
            }

            override fun reject(exception: Throwable) {
                result.completeExceptionally(exception.toJustTrackException())
            }
        },
    )
    return result
}

// Each native task that waits for another one wraps the error in one more ExecutionException. A CancellationException
// here comes from the native SDK, not from the app's coroutine. Passed on as it is, it would end that coroutine without
// an error.
private fun Throwable.toJustTrackException(): JustTrackException {
    val nativeError = generateSequence(this) { (it as? ExecutionException)?.cause }.last()
    return when (nativeError) {
        is NativeSdkNotTrackingException -> SdkNotTrackingException(nativeError.message, nativeError)
        else -> JustTrackException(nativeError.message, nativeError)
    }
}
