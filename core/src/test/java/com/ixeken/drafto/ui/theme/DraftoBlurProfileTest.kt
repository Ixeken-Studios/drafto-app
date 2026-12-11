package com.ixeken.drafto.ui.theme

import dev.chrisbanes.haze.HazePerformanceMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DraftoBlurProfileTest {

    @Test
    fun fromStorageKey_mapsKnownKeysAndFallsBackToAuto() {
        assertEquals(DraftoBlurProfile.Auto, DraftoBlurProfile.fromStorageKey("auto"))
        assertEquals(DraftoBlurProfile.Performance, DraftoBlurProfile.fromStorageKey("PERFORMANCE"))
        assertEquals(DraftoBlurProfile.Balanced, DraftoBlurProfile.fromStorageKey("balanced"))
        assertEquals(DraftoBlurProfile.Quality, DraftoBlurProfile.fromStorageKey("quality"))
        assertEquals(DraftoBlurProfile.Auto, DraftoBlurProfile.fromStorageKey(null))
        assertEquals(DraftoBlurProfile.Auto, DraftoBlurProfile.fromStorageKey("unknown"))
    }

    @Test
    fun resolvePerformanceMode_autoAdaptsToReduceMotionAndDeviceConstraints() {
        assertEquals(
            HazePerformanceMode.Balanced,
            DraftoBlurProfile.Auto.resolvePerformanceMode(
                isReduceMotionEnabled = false,
                isLowPowerOrLowRam = false
            )
        )
        assertEquals(
            HazePerformanceMode.Performance,
            DraftoBlurProfile.Auto.resolvePerformanceMode(
                isReduceMotionEnabled = true,
                isLowPowerOrLowRam = false
            )
        )
        assertEquals(
            HazePerformanceMode.Performance,
            DraftoBlurProfile.Auto.resolvePerformanceMode(
                isReduceMotionEnabled = false,
                isLowPowerOrLowRam = true
            )
        )
    }

    @Test
    fun resolvePerformanceMode_explicitProfilesMapDirectly() {
        assertEquals(
            HazePerformanceMode.Performance,
            DraftoBlurProfile.Performance.resolvePerformanceMode(isReduceMotionEnabled = false)
        )
        assertEquals(
            HazePerformanceMode.Balanced,
            DraftoBlurProfile.Balanced.resolvePerformanceMode(isReduceMotionEnabled = true)
        )
        assertEquals(
            HazePerformanceMode.Quality,
            DraftoBlurProfile.Quality.resolvePerformanceMode(isReduceMotionEnabled = true)
        )
    }

    @Test
    fun shouldDisableNoise_onlyTrueWhenResolvedToPerformance() {
        assertTrue(DraftoBlurProfile.Performance.shouldDisableNoise())
        assertTrue(DraftoBlurProfile.Auto.shouldDisableNoise(isReduceMotionEnabled = true))
        assertFalse(DraftoBlurProfile.Auto.shouldDisableNoise(isReduceMotionEnabled = false))
        assertFalse(DraftoBlurProfile.Balanced.shouldDisableNoise())
        assertFalse(DraftoBlurProfile.Quality.shouldDisableNoise())
    }
}
