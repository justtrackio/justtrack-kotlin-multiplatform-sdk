package io.justtrack.kmp.events

import io.justtrack.kmp.AppEvent

/**
 * What happened to an ad, for example it loaded, showed or was clicked. Takes custom dimensions too. Null or empty
 * values leave their dimension out.
 */
public class JtAdEvent : AppEvent {
    /** The event with a [duration] in [unit]. */
    @Suppress("LongParameterList") // One parameter per dimension.
    public constructor(
        jtAction: String,
        jtAdBundleId: String?,
        jtAdInstanceName: String?,
        jtAdNetwork: String?,
        jtAdPlacement: String?,
        jtAdSdk: String?,
        jtAdSegment: String?,
        jtAdUnit: String?,
        jtAdTestGroup: String?,
        duration: Double,
        unit: TimeUnitGroup,
    ) : this(jtAction, jtAdBundleId, jtAdInstanceName, jtAdNetwork, jtAdPlacement, jtAdSdk, jtAdSegment, jtAdUnit, jtAdTestGroup) {
        setValue(duration, unit.base)
    }

    /** The event without a value. */
    @Suppress("LongParameterList") // One parameter per dimension.
    public constructor(
        jtAction: String,
        jtAdBundleId: String?,
        jtAdInstanceName: String?,
        jtAdNetwork: String?,
        jtAdPlacement: String?,
        jtAdSdk: String?,
        jtAdSegment: String?,
        jtAdUnit: String?,
        jtAdTestGroup: String?,
    ) : super(NAME) {
        addDimension(Dimension.JT_ACTION, jtAction)
        addDimension(Dimension.JT_AD_BUNDLE_ID, jtAdBundleId)
        addDimension(Dimension.JT_AD_INSTANCE_NAME, jtAdInstanceName)
        addDimension(Dimension.JT_AD_NETWORK, jtAdNetwork)
        addDimension(Dimension.JT_AD_PLACEMENT, jtAdPlacement)
        addDimension(Dimension.JT_AD_SDK, jtAdSdk)
        addDimension(Dimension.JT_AD_SEGMENT, jtAdSegment)
        addDimension(Dimension.JT_AD_UNIT, jtAdUnit)
        addDimension(Dimension.JT_AD_TEST_GROUP, jtAdTestGroup)
    }

    /** Constants of [JtAdEvent]. */
    public companion object {
        /** The event name the SDK sends. */
        public const val NAME: String = "jt_ad"
    }
}
