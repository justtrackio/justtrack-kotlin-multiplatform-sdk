package io.justtrack.kmp

import io.justtrack.kmp.exceptions.JustTrackException
import io.justtrack.kmp.exceptions.SdkNotTrackingException
import kotlinx.coroutines.Deferred
import kotlin.coroutines.cancellation.CancellationException

/**
 * The outcome of a call that returns at once while the SDK keeps working on it, for example tracking an event.
 * Await it or ignore it: ignoring it doesn't stop the work.
 */
public class TrackingResult internal constructor(private val result: Deferred<*>) {
    /**
     * Suspends until the SDK has sent what the call tracked. The SDK stores it and retries until the server has it, so
     * this can take long while the device is offline, and it might never return, for example when the SDK stops first.
     * Cancelling the waiting coroutine only stops the waiting. Awaiting again ends the same way.
     *
     * @throws SdkNotTrackingException when the SDK isn't running.
     * @throws JustTrackException when the SDK rejects the call for another reason.
     */
    @Throws(JustTrackException::class, CancellationException::class)
    public suspend fun await() {
        result.await()
    }
}
