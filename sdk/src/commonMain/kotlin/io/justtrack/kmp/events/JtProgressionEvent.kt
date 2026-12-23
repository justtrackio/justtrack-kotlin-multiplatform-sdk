package io.justtrack.kmp.events

import io.justtrack.kmp.AppEvent

/**
 * The user's progress in the game, for example a level started or completed. Takes custom dimensions too. Null or empty
 * values leave their dimension out.
 */
public class JtProgressionEvent : AppEvent {
    /** The event for a predefined [jtAction], without a value. */
    public constructor(
        jtAction: Action,
        jtProgression1: String?,
        jtProgression2: String?,
        jtProgression3: String?,
    ) : this(jtAction.encodedName, jtProgression1, jtProgression2, jtProgression3)

    /** The event for a predefined [jtAction], with a [duration] in [unit]. */
    public constructor(
        jtAction: Action,
        jtProgression1: String?,
        jtProgression2: String?,
        jtProgression3: String?,
        duration: Double,
        unit: TimeUnitGroup,
    ) : this(jtAction.encodedName, jtProgression1, jtProgression2, jtProgression3, duration, unit)

    /** The event with a [duration] in [unit]. */
    public constructor(
        jtAction: String,
        jtProgression1: String?,
        jtProgression2: String?,
        jtProgression3: String?,
        duration: Double,
        unit: TimeUnitGroup,
    ) : this(jtAction, jtProgression1, jtProgression2, jtProgression3) {
        setValue(duration, unit.base)
    }

    /** The event without a value. */
    public constructor(
        jtAction: String,
        jtProgression1: String?,
        jtProgression2: String?,
        jtProgression3: String?,
    ) : super(NAME) {
        addDimension(Dimension.JT_ACTION, jtAction)
        addDimension(Dimension.JT_PROGRESSION_1, jtProgression1)
        addDimension(Dimension.JT_PROGRESSION_2, jtProgression2)
        addDimension(Dimension.JT_PROGRESSION_3, jtProgression3)
    }

    /** The predefined progression actions. */
    public enum class Action(internal val encodedName: String) {
        /** The user started the progression. */
        START("start"),

        /** The user completed the progression. */
        COMPLETE("complete"),

        /** The user failed the progression. */
        FAIL("fail"),
    }

    /** Constants of [JtProgressionEvent]. */
    public companion object {
        /** The event name the SDK sends. */
        public const val NAME: String = "jt_progression"
    }
}
