package io.justtrack.kmp.events

import io.justtrack.kmp.AppEvent

/** How to read the value of an [AppEvent]. [toString] returns the unit's name, for example `count`. */
public enum class Unit(private val unit: String) {
    /** How many times something happened. */
    COUNT("count"),

    /** How long something took, in milliseconds. */
    MILLISECONDS("milliseconds"),

    /** How long something took, in seconds. The SDK sends the value in [MILLISECONDS]. */
    SECONDS("seconds"),
    ;

    override fun toString(): String = unit
}
