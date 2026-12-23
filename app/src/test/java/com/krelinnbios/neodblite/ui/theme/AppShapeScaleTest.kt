package com.krelinnbios.neodblite.ui.theme

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppShapeScaleTest {
    @Test
    fun eachComponentRoleHasDifferentCornerScale() {
        val sizes = listOf(
            appShapes.extraSmall, appShapes.small, appShapes.medium,
            appShapes.large, appShapes.extraLarge
        ).map { it.topStart.toPx(Size(100f, 100f), Density(1f)) }
        assertEquals(listOf(8f, 12f, 14f, 20f, 28f), sizes)
        assertTrue(sizes.zipWithNext().all { (small, large) -> small < large })
    }
}
