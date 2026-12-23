package io.justtrack.kmp.events

import io.justtrack.kmp.AppEvent

/** A login of the user. Takes custom dimensions too. Null or empty values leave their dimension out. */
public class JtLoginEvent(
    jtAction: String,
    jtMethod: String?,
) : AppEvent(NAME) {
    init {
        addDimension(Dimension.JT_ACTION, jtAction)
        addDimension(Dimension.JT_METHOD, jtMethod)
    }

    /** Constants of [JtLoginEvent]. */
    public companion object {
        /** The event name the SDK sends. */
        public const val NAME: String = "jt_login"
    }
}
