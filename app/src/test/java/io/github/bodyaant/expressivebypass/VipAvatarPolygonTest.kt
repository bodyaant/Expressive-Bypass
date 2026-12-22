package io.github.bodyaant.expressivebypass

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import io.github.bodyaant.expressivebypass.ui.theme.VipAvatarPolygons
import io.github.bodyaant.expressivebypass.ui.theme.vipAvatarPolygon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
class VipAvatarPolygonTest {

    @Test
    fun vipAvatarPolygons_containsExactAllowedCircularSet() {
        val expected = setOf(
            MaterialShapes.Circle,
            MaterialShapes.Cookie4Sided,
            MaterialShapes.Cookie6Sided,
            MaterialShapes.Cookie7Sided,
            MaterialShapes.Cookie9Sided,
            MaterialShapes.Cookie12Sided,
            MaterialShapes.Sunny,
            MaterialShapes.VerySunny,
            MaterialShapes.SoftBurst,
            MaterialShapes.Clover8Leaf,
            MaterialShapes.Flower
        )

        assertEquals(11, VipAvatarPolygons.size)
        assertEquals(expected, VipAvatarPolygons.toSet())
    }

    @Test
    fun vipAvatarPolygons_excludesNonCircularShapes() {
        val disallowed = listOf(
            MaterialShapes.Bun,
            MaterialShapes.ClamShell,
            MaterialShapes.Gem,
            MaterialShapes.PuffyDiamond,
            MaterialShapes.SoftBoom,
            MaterialShapes.Clover4Leaf
        )

        for (shape in disallowed) {
            assertFalse("Disallowed shape must not be in VipAvatarPolygons", shape in VipAvatarPolygons)
        }
    }

    @Test
    fun vipAvatarPolygon_isDeterministicAndHandlesEdgeCases() {
        val identifiers = listOf("", "Vip", "Мама", "polygenelubricants")
        assertEquals(Int.MIN_VALUE, "polygenelubricants".hashCode())

        for (id in identifiers) {
            val first = vipAvatarPolygon(id)
            val second = vipAvatarPolygon(id)
            assertEquals("Expected deterministic result for '$id'", first, second)
            assertTrue("Expected allowed polygon for '$id'", first in VipAvatarPolygons)
        }
    }
}
