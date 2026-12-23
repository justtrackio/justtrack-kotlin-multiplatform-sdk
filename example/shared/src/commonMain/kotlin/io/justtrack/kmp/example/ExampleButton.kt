package io.justtrack.kmp.example

import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine

/** A button on the example screen that runs one SDK call. Its [title] also starts the call's output line. */
internal class ExampleButton(
    val title: String,
    private val action: suspend () -> String,
) {
    /** Runs the SDK call on the calling thread until it suspends, and adds its result, or what it threw, to [ExampleOutput]. */
    fun tap() {
        action.startCoroutine(
            Continuation(EmptyCoroutineContext) { result ->
                ExampleOutput.add(result.fold({ "$title: $it" }, { "$title failed: $it" }))
            },
        )
    }
}
