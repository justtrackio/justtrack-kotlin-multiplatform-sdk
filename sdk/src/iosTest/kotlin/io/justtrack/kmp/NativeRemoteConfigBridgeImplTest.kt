package io.justtrack.kmp

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NativeRemoteConfigBridgeImplTest {
    @Test
    fun narrowsToIntWithinItsRangeOnly() {
        assertEquals(Int.MAX_VALUE, Int.MAX_VALUE.toLong().toIntOrNull())
        assertEquals(Int.MIN_VALUE, Int.MIN_VALUE.toLong().toIntOrNull())
        assertNull((Int.MAX_VALUE + 1L).toIntOrNull())
        assertNull((Int.MIN_VALUE - 1L).toIntOrNull())
    }
}
