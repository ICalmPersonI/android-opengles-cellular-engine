package com.calmperson.cellularengine

import com.calmperson.cellularengine.spatialgrid.SpatialHash
import junit.framework.TestCase.assertEquals
import org.junit.Assert.assertThrows
import kotlin.test.Test


class SpatialHashTest {

    @Test
    fun packCoordinates_ValidInput_CorrectHash() {
        val x = 123456
        val y = 654321
        val hash = SpatialHash.packCoordinates(x, y)
        assertEquals(x, SpatialHash.unpackX(hash))
        assertEquals(y, SpatialHash.unpackY(hash))
    }

    @Test
    fun packCoordinates_MinValueX_ExceptionThrown() {
        val x = Int.MIN_VALUE
        val y = 0
        assertThrows(IllegalArgumentException::class.java) {
            SpatialHash.packCoordinates(x, y)
        }
    }

    @Test
    fun packCoordinates_MinValueY_ExceptionThrown() {
        val x = 0
        val y = Int.MIN_VALUE
        assertThrows(IllegalArgumentException::class.java) {
            SpatialHash.packCoordinates(x, y)
        }
    }

    @Test
    fun packCoordinates_MaxValueX_ExceptionThrown() {
        val x = Int.MAX_VALUE
        val y = 0
        assertThrows(IllegalArgumentException::class.java) {
            SpatialHash.packCoordinates(x, y)
        }
    }

    @Test
    fun packCoordinates_MaxValueY_ExceptionThrown() {
        val x = 0
        val y = Int.MAX_VALUE
        assertThrows(IllegalArgumentException::class.java) {
            SpatialHash.packCoordinates(x, y)
        }
    }

    @Test
    fun unpackX_HashFromKnownCoordinates_ReturnsCorrectX() {
        val x = 42
        val y = 99
        val hash = SpatialHash.packCoordinates(x, y)
        assertEquals(x, SpatialHash.unpackX(hash))
    }

    @Test
    fun unpackY_HashFromKnownCoordinates_ReturnsCorrectY() {
        val x = 42
        val y = 99
        val hash = SpatialHash.packCoordinates(x, y)
        assertEquals(y, SpatialHash.unpackY(hash))
    }

    @Test
    fun packCoordinates_NegativeValues_CorrectUnpacking() {
        val x = -123456
        val y = -654321
        val hash = SpatialHash.packCoordinates(x, y)
        assertEquals(x, SpatialHash.unpackX(hash))
        assertEquals(y, SpatialHash.unpackY(hash))
    }
}