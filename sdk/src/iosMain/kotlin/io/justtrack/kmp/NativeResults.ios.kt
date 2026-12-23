package io.justtrack.kmp

import io.justtrack.kmp.exceptions.JustTrackException
import io.justtrack.kmp.exceptions.SdkNotTrackingException
import io.justtrack.kmp.internal.shim.JTKError
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Deferred
import platform.Foundation.NSError

// Native futures can't be cancelled, so cancelling a coroutine that awaits the result only stops the waiting. The
// completions must not throw: a Kotlin exception can't pass through the Objective-C code that calls them.

/** The outcome of a shim call that completes with a value or an error. */
internal fun <T : Any> deferredValue(call: (completion: (T?, NSError?) -> Unit) -> Unit): Deferred<T> {
    val result = CompletableDeferred<T>()
    call { value, error ->
        if (value != null) result.complete(value) else result.completeExceptionally(error.toJustTrackException())
    }
    return result
}

/**
 * The outcome of a shim call without a result value (`Future<Void>` or an `(Error?) -> Void` completion in the iOS SDK):
 * no error means it succeeded.
 */
internal fun deferredVoid(call: (completion: (NSError?) -> Unit) -> Unit): Deferred<Unit> {
    val result = CompletableDeferred<Unit>()
    call { error ->
        if (error == null) result.complete(Unit) else result.completeExceptionally(error.toJustTrackException())
    }
    return result
}

internal fun NSError?.toJustTrackException(): JustTrackException {
    val stopped = JTKError.stopped()
    return when {
        this == null -> JustTrackException("The SDK failed without an error.", null)
        domain == stopped.domain && code == stopped.code -> SdkNotTrackingException(localizedDescription, null)
        else -> JustTrackException(localizedDescription, null)
    }
}
