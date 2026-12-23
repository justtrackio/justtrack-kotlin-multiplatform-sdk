package io.justtrack.kmp

import io.justtrack.AsyncFuture
import io.justtrack.kmp.config.Assignment
import io.justtrack.kmp.config.JusttrackRemoteConfigSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.fail
import io.justtrack.config.Assignment as NativeAssignment
import io.justtrack.config.JusttrackRemoteConfigSettings as NativeRemoteConfigSettings
import io.justtrack.config.RemoteConfig as NativeRemoteConfig

class NativeRemoteConfigBridgeImplTest {
    private val nativeRemoteConfig = FakeNativeRemoteConfig()
    private val remoteConfig = NativeRemoteConfigBridgeImpl(nativeRemoteConfig)

    @Test
    fun mapsEveryFieldOfTheAssignments() {
        nativeRemoteConfig.assignments = listOf(
            nativeAssignment(configKey = "key 1", configValue = "value 1", experimentId = "experiment 1", isPending = true),
            nativeAssignment(configKey = "key 2", configValue = "value 2", experimentId = "experiment 2", isPending = false),
        )
        assertEquals(
            listOf(
                Assignment(configKey = "key 1", configValue = "value 1", experimentId = "experiment 1", isPending = true),
                Assignment(configKey = "key 2", configValue = "value 2", experimentId = "experiment 2", isPending = false),
            ),
            remoteConfig.getAll(),
        )
    }

    @Test
    fun hasNoAssignmentsBeforeTheFirstFetch() {
        nativeRemoteConfig.assignments = null
        assertEquals(emptyList(), remoteConfig.getAll())
    }

    @Test
    fun returnsTheValuesOfTheKey() {
        assertEquals(true, remoteConfig.getBoolean(KEY))
        assertEquals(DOUBLE_VALUE, remoteConfig.getDouble(KEY))
        assertEquals(INT_VALUE, remoteConfig.getInt(KEY))
        assertEquals(LONG_VALUE, remoteConfig.getLong(KEY))
        assertEquals(STRING_VALUE, remoteConfig.getString(KEY))
    }

    @Test
    fun returnsNoValuesForAnotherKey() {
        assertNull(remoteConfig.getBoolean("other key"))
        assertNull(remoteConfig.getDouble("other key"))
        assertNull(remoteConfig.getInt("other key"))
        assertNull(remoteConfig.getLong("other key"))
        assertNull(remoteConfig.getString("other key"))
    }

    @Test
    fun setsTheNativeSettings() {
        remoteConfig.setConfig(JusttrackRemoteConfigSettings(minimumFetchIntervalInSeconds = 60))
        assertEquals(NativeRemoteConfigSettings(minimumFetchIntervalInSeconds = 60), nativeRemoteConfig.settings)
    }

    // The constructor is internal to the native SDK, but public in its bytecode.
    private fun nativeAssignment(configKey: String, configValue: String, experimentId: String, isPending: Boolean): NativeAssignment =
        NativeAssignment::class.java
            .getConstructor(String::class.java, String::class.java, String::class.java, Boolean::class.javaPrimitiveType)
            .newInstance(configKey, configValue, experimentId, isPending)

    private class FakeNativeRemoteConfig : NativeRemoteConfig {
        var assignments: List<NativeAssignment>? = null
        var settings: NativeRemoteConfigSettings? = null

        override fun fetch(): AsyncFuture<Void?> = fail("Not used by the mapping.")

        override fun activate(experiments: List<String>): AsyncFuture<Void?> = fail("Not used by the mapping.")

        override fun fetchAndActivate(): AsyncFuture<Void?> = fail("Not used by the mapping.")

        override fun setConfig(settings: NativeRemoteConfigSettings) {
            this.settings = settings
        }

        override fun getAll(): List<NativeAssignment>? = assignments

        override fun getBoolean(configKey: String): Boolean? = true.takeIf { configKey == KEY }

        override fun getDouble(configKey: String): Double? = DOUBLE_VALUE.takeIf { configKey == KEY }

        override fun getInt(configKey: String): Int? = INT_VALUE.takeIf { configKey == KEY }

        override fun getLong(configKey: String): Long? = LONG_VALUE.takeIf { configKey == KEY }

        override fun getString(configKey: String): String? = STRING_VALUE.takeIf { configKey == KEY }
    }

    private companion object {
        const val KEY = "key"
        const val DOUBLE_VALUE = 1.5
        const val INT_VALUE = 7
        const val LONG_VALUE = 8_000_000_000L
        const val STRING_VALUE = "value"
    }
}
