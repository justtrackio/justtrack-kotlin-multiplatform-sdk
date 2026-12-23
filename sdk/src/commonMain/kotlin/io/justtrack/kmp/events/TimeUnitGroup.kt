package io.justtrack.kmp.events

/** The time units of [Unit], for the durations of predefined events. */
public enum class TimeUnitGroup(
    /** The [Unit] the event gets. */
    public val base: Unit,
) {
    /** See [Unit.MILLISECONDS]. */
    MILLISECONDS(Unit.MILLISECONDS),

    /** See [Unit.SECONDS]. */
    SECONDS(Unit.SECONDS),
    ;

    override fun toString(): String = base.toString()
}
