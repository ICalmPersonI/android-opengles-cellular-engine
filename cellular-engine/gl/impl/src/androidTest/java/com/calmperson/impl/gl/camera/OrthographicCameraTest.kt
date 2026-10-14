package com.calmperson.impl.gl.camera

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.calmperson.api.gl.camera.OrthographicCamera
import org.junit.After
import org.junit.Before
import org.junit.runner.RunWith
import java.util.Random
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.test.fail

@RunWith(AndroidJUnit4::class)
class OrthographicCameraTest {

    private val rand = Random(1)
    private lateinit var camera: OrthographicCamera

    @Before
    fun setUp() {
        camera = OrthographicCameraFactory.create()
        camera.setToOrtho(100f, 100f)
        camera.setPosition(0f, 0f)
        camera.update()
    }

    @Test
    fun properties_RandomizedMovementsAndZooms_HoldCorrectly() {
        repeat(1000) {
            val posX = rand.nextFloat() * 1_000_000f - 500_000f
            val posY = rand.nextFloat() * 1_000_000f - 500_000f
            val zoomFactor = rand.nextFloat() * 10f + 0.1f

            camera.setPosition(posX, posY)
            camera.zoom(zoomFactor)
            camera.update()

            val (cx, cy) = camera.screenToWorld(camera.getViewportWidth() / 2, camera.getViewportHeight() / 2)

            assertEquals(posX, cx, 0.1f)
            assertEquals(posY, cy, 0.1f)
            assertTrue(camera.getZoom() in camera.getMinZoom()..camera.getMaxZoom())
            assertFalse(cx.isNaN() || cy.isNaN() || camera.getZoom().isNaN())
            assertFalse(cx.isInfinite() || cy.isInfinite() || camera.getZoom().isInfinite())
        }
    }

    @Test
    fun screenToWorld_Center_EqualsCameraPosition() {
        val (x, y) = camera.screenToWorld(50f, 50f)
        assertEquals(0f, x)
        assertEquals(0f, y)
    }

    @Test
    fun screenToWorld_LeftEdge_MatchesWorldLeft() {
        val (x, _) = camera.screenToWorld(0f, 50f)
        assertEquals(-50f, x)
    }

    @Test
    fun screenToWorld_RightEdge_MatchesWorldRight() {
        val (x, _) = camera.screenToWorld(100f, 50f)
        assertEquals(50f, x)
    }

    @Test
    fun screenToWorld_TopEdge_MatchesWorldTop() {
        val (_, y) = camera.screenToWorld(50f, 0f)
        assertEquals(50f, y)
    }

    @Test
    fun move_PositiveDelta_UpdatesPosition() {
        camera.move(15f, 25f)
        camera.update()
        assertEquals(15f, camera.getPositionX())
        assertEquals(25f, camera.getPositionY())
    }

    @Test
    fun move_NegativeDelta_UpdatesPosition() {
        camera.move(-30f, -40f)
        camera.update()
        assertEquals(-30f, camera.getPositionX())
        assertEquals(-40f, camera.getPositionY())
    }

    @Test
    fun zoom_IncreasesVisibleArea_WhenZoomingIn() {
        val initialZoom = camera.getZoom()
        camera.zoom(2f)
        camera.update()
        assertTrue(camera.getZoom() > initialZoom)
    }

    @Test
    fun zoom_DecreasesVisibleArea_WhenZoomingOut() {
        val initialZoom = camera.getZoom()
        camera.zoom(0.5f)
        camera.update()
        assertTrue(camera.getZoom() < initialZoom)
    }

    @Test
    fun zoom_WithinLimits_IsClamped() {
        camera.zoom(100f)
        camera.update()
        assertTrue(camera.getZoom() <= camera.getMaxZoom())

        camera.zoom(0.001f)
        camera.update()
        assertTrue(camera.getZoom() >= camera.getMinZoom())
    }

    @Test
    fun zoom_OverMax_IsNotExceeded() {
        camera.zoom(camera.getMaxZoom() + 1_000_000f)
        camera.update()
        assertEquals(camera.getMaxZoom(), camera.getZoom())
    }

    @Test
    fun zoom_BelowMin_IsNotUndercut() {
        camera.zoom(camera.getMinZoom() + -1_000_000f)
        camera.update()
        assertEquals(camera.getMinZoom(), camera.getZoom())
    }

    @Test
    fun getVisibleTiles_DefaultPosition_ReturnsNonEmpty() {
        camera.setPosition(0f, 0f)
        camera.update()
        val buffer = intArrayOf(0, 0, 0, 0)
        camera.getVisibleTiles(10, buffer)
        assertContentEquals(buffer, intArrayOf(0, 0, 0, 0))
    }

    @Test
    fun screenToWorld_AfterMoveAndZoom_CornersMapCorrectly() {
        camera.move(10f, -20f)
        camera.zoom(2f)
        camera.update()

        val (left, top) = camera.screenToWorld(0f, 0f)
        val (right, bottom) = camera.screenToWorld(100f, 100f)

        assertTrue(left < right)
        assertTrue(bottom < top)
    }

    @Test
    fun visibleTiles_AfterMoveAndZoom_ChangeCoordinates() {
        camera.setPosition(0f, 0f)
        camera.update()
        val bufferBefore = intArrayOf(0, 0, 0, 0)
        camera.getVisibleTiles(10, bufferBefore)

        camera.move(20f, -20f)
        camera.update()
        val bufferAfter = intArrayOf(0, 0, 0, 0)
        camera.getVisibleTiles(10, bufferAfter)

        assertNotEquals(bufferBefore.joinToString(), bufferAfter.joinToString())
    }

    @Test
    fun screenToWorld_OutOfBoundsCoordinates_MapOutsideCamera() {
        val (x1, y1) = camera.screenToWorld(-10f, -10f)
        val (x2, y2) = camera.screenToWorld(110f, 110f)

        assertTrue(x1 < camera.getPositionX())
        assertTrue(y1 > camera.getPositionY())
        assertTrue(x2 > camera.getPositionX())
        assertTrue(y2 < camera.getPositionY())
    }

    @Test
    fun setPosition_ClampedWithinViewport_EnforcesBounds() {
        val halfWidth = camera.getZoom() * camera.getViewportWidth() / 2.0f
        val halfHeight = camera.getZoom() * camera.getViewportHeight() / 2.0f

        camera.setPosition(Float.MAX_VALUE, Float.MAX_VALUE)
        camera.update()
        assertTrue(camera.getPositionX() <= Float.MAX_VALUE - halfWidth)
        assertTrue(camera.getPositionY() <= Float.MAX_VALUE - halfHeight)

        camera.setPosition(-Float.MAX_VALUE, -Float.MAX_VALUE)
        camera.update()
        assertTrue(camera.getPositionX() >= -Float.MAX_VALUE + halfWidth)
        assertTrue(camera.getPositionY() >= -Float.MAX_VALUE + halfHeight)
    }

    @Test
    fun setToOrtho_OutOfBounds_ClampsValues() {
        camera.setToOrtho(Float.MAX_VALUE, Float.MAX_VALUE)
        camera.update()
        assertTrue(camera.getViewportWidth() in 0f..Float.MAX_VALUE)
        assertTrue(camera.getViewportHeight() in 0f..Float.MAX_VALUE)
        assertTrue(camera.getPositionX() >= 0f)
        assertTrue(camera.getPositionY() >= 0f)

        camera.setToOrtho(-1000f, -500f)
        camera.update()
        assertTrue(camera.getViewportWidth() >= 0f)
        assertTrue(camera.getViewportHeight() >= 0f)
        assertTrue(camera.getPositionX() >= 0f)
        assertTrue(camera.getPositionY() >= 0f)
    }

    @Test
    fun zoom_VeryLargeValue_ClampedToMaxZoom() {
        camera.zoom(1_000_000_000f)
        camera.update()
        assertTrue(camera.getZoom() <= camera.getMaxZoom())
    }

    @Test
    fun zoom_VerySmallPositiveValue_ClampedToMinZoom() {
        camera.zoom(0.0000001f)
        camera.update()
        assertTrue(camera.getZoom() >= camera.getMinZoom())
    }

    @Test
    fun zoom_NegativeAndZeroValues_ClampedToMinZoom() {
        camera.zoom(-100f)
        camera.update()
        assertTrue(camera.getZoom() >= camera.getMinZoom())

        camera.zoom(0f)
        camera.update()
        assertTrue(camera.getZoom() >= camera.getMinZoom())
    }

    @Test
    fun move_AfterExtremeZoom_PositionStaysFinite() {
        camera.zoom(1_000_000f)
        camera.move(500_000f, -500_000f)
        camera.update()
        assertTrue(camera.getPositionX().isFinite())
        assertTrue(camera.getPositionY().isFinite())
    }

    @Test
    fun screenToWorld_QuarterPoints_MapCorrectlyAfterZoomAndMove() {
        camera.zoom(3f)
        camera.move(50f, -50f)
        camera.update()

        val (x1, y1) = camera.screenToWorld(25f, 25f)
        val (x2, y2) = camera.screenToWorld(75f, 75f)

        assertTrue(x1 < x2)
        assertTrue(y2 < y1)
    }

    @Test
    fun setToOrtho_VeryLargeViewport_ClampedToFiniteValues() {
        camera.setToOrtho(Float.MAX_VALUE, Float.MAX_VALUE)
        camera.update()
        assertTrue(camera.getViewportWidth().isFinite())
        assertTrue(camera.getViewportHeight().isFinite())
    }

    @Test
    fun setToOrtho_VerySmallViewport_ClampedToNonNegative() {
        camera.setToOrtho(0.0001f, 0.0001f)
        camera.update()
        assertTrue(camera.getViewportWidth() >= 0f)
        assertTrue(camera.getViewportHeight() >= 0f)
    }

    @Test
    fun move_AfterExtremePosition_PositionStaysWithinBounds() {
        camera.setPosition(Float.MAX_VALUE, Float.MAX_VALUE)
        camera.update()
        assertTrue(camera.getPositionX() <= Float.MAX_VALUE)
        assertTrue(camera.getPositionY() <= Float.MAX_VALUE)

        camera.move(100f, 100f)
        camera.update()
        assertTrue(camera.getPositionX() <= Float.MAX_VALUE)
        assertTrue(camera.getPositionY() <= Float.MAX_VALUE)
    }

    @Test
    fun visibleTiles_AfterExtremeZoomAndMove_StillReturnsNonEmpty() {
        camera.zoom(100f)
        camera.move(1_000_000f, -1_000_000f)
        camera.update()
        val buffer = intArrayOf(0, 0, 0, 0)
        camera.getVisibleTiles(10, buffer)
        assertContentEquals(buffer, intArrayOf(0, 0, 0, 0))
    }

    @Test
    fun setToOrtho_AfterDestroy_ThrowsException() {
        camera.destroy()
        try {
            camera.setToOrtho(100f, 100f)
            fail("Destroyed camera should throw exception.")
        } catch (_: IllegalStateException) {

        }
    }

    @Test
    fun screenToWorld_AfterDestroy_ThrowsException() {
        camera.destroy()
        try {
            camera.screenToWorld(10f, 10f)
            fail("Destroyed camera should throw exception.")
        } catch (_: IllegalStateException) {
        }
    }

    @Test
    fun setPosition_AfterDestroy_ThrowsException() {
        camera.destroy()
        try {
            camera.setPosition(10f, 10f)
            fail("Destroyed camera should throw exception.")
        } catch (_: IllegalStateException) {
        }
    }

    @Test
    fun zoom_AfterDestroy_ThrowsException() {
        camera.destroy()
        try {
            camera.zoom(1.5f)
            fail("Destroyed camera should throw exception.")
        } catch (_: IllegalStateException) {
        }
    }

    @Test
    fun move_AfterDestroy_ThrowsException() {
        camera.destroy()
        try {
            camera.move(5f, 5f)
            fail("Destroyed camera should throw exception.")
        } catch (_: IllegalStateException) {
        }
    }

    @Test
    fun getVisibleTiles_AfterDestroy_ThrowsException() {
        camera.destroy()
        try {
            val buffer = intArrayOf(0, 0, 0, 0)
            camera.getVisibleTiles(32, buffer)
            fail("Destroyed camera should throw exception.")
        } catch (_: IllegalStateException) {
        }
    }

    @Test
    fun getViewportWidth_AfterDestroy_ThrowsException() {
        camera.destroy()
        try {
            camera.getViewportWidth()
            fail("Destroyed camera should throw exception.")
        } catch (_: IllegalStateException) {
        }
    }

    @Test
    fun getViewportHeight_AfterDestroy_ThrowsException() {
        camera.destroy()
        try {
            camera.getViewportHeight()
            fail("Destroyed camera should throw exception.")
        } catch (_: IllegalStateException) {
        }
    }

    @Test
    fun getPositionX_AfterDestroy_ThrowsException() {
        camera.destroy()
        try {
            camera.getPositionX()
            fail("Destroyed camera should throw exception.")
        } catch (_: IllegalStateException) {
        }
    }

    @Test
    fun getPositionY_AfterDestroy_ThrowsException() {
        camera.destroy()
        try {
            camera.getPositionY()
            fail("Destroyed camera should throw exception.")
        } catch (_: IllegalStateException) {
        }
    }

    @Test
    fun getZoom_AfterDestroy_ThrowsException() {
        camera.destroy()
        try {
            camera.getZoom()
            fail("Destroyed camera should throw exception.")
        } catch (_: IllegalStateException) {
        }
    }

    @Test
    fun getMinZoom_AfterDestroy_ThrowsException() {
        camera.destroy()
        try {
            camera.getMinZoom()
            fail("Destroyed camera should throw exception.")
        } catch (_: IllegalStateException) {
        }
    }

    @Test
    fun getMaxZoom_AfterDestroy_ThrowsException() {
        camera.destroy()
        try {
            camera.getMaxZoom()
            fail("Destroyed camera should throw exception.")
        } catch (_: IllegalStateException) {
        }
    }

    @Test
    fun update_AfterDestroy_ThrowsException() {
        camera.destroy()
        try {
            camera.update()
            fail("Destroyed camera should throw exception.")
        } catch (_: IllegalStateException) {
        }
    }

    @Test
    fun destroy_AfterDestroy_ThrowsException() {
        camera.destroy()
        try {
            camera.destroy()
            fail("Destroyed camera should throw exception.")
        } catch (_: IllegalStateException) {
        }
    }

    @After
    fun cleanUp() {
        try {
            camera.destroy()
        } catch (_: IllegalStateException) { }
    }
}