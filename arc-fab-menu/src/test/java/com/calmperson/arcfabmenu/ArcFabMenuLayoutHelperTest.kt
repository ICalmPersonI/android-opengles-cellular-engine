package com.calmperson.arcfabmenu

import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ArcFabMenuLayoutHelperTest {

    private data class CalculatePointsFunTestCase(
        val left: Int, val top: Int, val right: Int, val bottom: Int,
        val buttonsNumber: Int, val arcPosition: ArcPosition, val buttonRadius: Int,
        val arcRadius: Float, val currentArcRadius: Float,
        val expected: List<Pair<Float, Float>>
    )

    private fun CalculatePointsFunTestCase.calculate(helper: ArcFabMenuLayoutHelper): List<Pair<Float, Float>> {
        return with(this) {
            helper.calculatePoints(
                left = left, top = top, right = right, bottom = bottom,
                buttonsNumber = buttonsNumber, arcPosition = arcPosition, buttonRadius = buttonRadius,
                arcRadius = arcRadius, currentArcRadius = currentArcRadius,
            )
        }
    }

    private val calculatePointsFuncValidDataSet = listOf(
        CalculatePointsFunTestCase(
            left = 0, top = 0, right = 100, bottom = 100,
            buttonsNumber = 3, arcPosition = ArcPosition.Left, buttonRadius = 10,
            arcRadius = 50f, currentArcRadius = 50f,
            expected = listOf(Pair(79.10254f, 41.201992f), Pair(54.64466f, 54.64466f), Pair(41.201992f, 79.10254f))
        ),
        CalculatePointsFunTestCase(
            left = 30, top = 45, right = 255, bottom = 10000,
            buttonsNumber = 0, arcPosition = ArcPosition.Right, buttonRadius = 35,
            arcRadius = 100f, currentArcRadius = 100f,
            expected = emptyList()
        ),
        CalculatePointsFunTestCase(
            left = 30, top = 45, right = 255, bottom = 10000,
            buttonsNumber = 2, arcPosition = ArcPosition.Right, buttonRadius = 12,
            arcRadius = 100f, currentArcRadius = 0f,
            expected = emptyList()
        ),
        CalculatePointsFunTestCase(
            left = 30, top = 45, right = 255, bottom = 1000,
            buttonsNumber = 5, arcPosition = ArcPosition.Left, buttonRadius = 44,
            arcRadius = 25f, currentArcRadius = 25f,
            expected = listOf(
                Pair(217.28467f, 980.19714f), Pair(189.30148f, 968.4167f),
                Pair(193.32233f, 938.3223f), Pair(223.4167f, 934.3015f), Pair(235.19717f, 962.28467f)
            )
        ),
        CalculatePointsFunTestCase(
            left = 14, top = 12, right = 247, bottom = 78,
            buttonsNumber = 7, arcPosition = ArcPosition.Right, buttonRadius = 5,
            arcRadius = 65f, currentArcRadius = 47f,
            expected = listOf(
                Pair(65.58688f, 66.78213f), Pair(63.146397f, 56.87252f), Pair(58.62437f, 47.723347f),
                Pair(52.234016f, 39.765984f), Pair(44.276657f, 33.37563f), Pair(35.127472f, 28.8536f),
                Pair(25.21788f, 26.413113f)
            )
        )
    )

    private val calculatePointsFuncInvalidDataSet = listOf(
        CalculatePointsFunTestCase(
            left = 0, top = 0, right = 100, bottom = 100,
            buttonsNumber = 3, arcPosition = ArcPosition.Left, buttonRadius = 10,
            arcRadius = 300f, currentArcRadius = 50f,
            expected = emptyList()
        ),
        CalculatePointsFunTestCase(
            left = 0, top = 0, right = 100, bottom = 100,
            buttonsNumber = 3, arcPosition = ArcPosition.Left, buttonRadius = 10,
            arcRadius = 25f, currentArcRadius = 50f,
            expected = emptyList()
        ),
        CalculatePointsFunTestCase(
            left = 0, top = 0, right = -300, bottom = 100,
            buttonsNumber = 3, arcPosition = ArcPosition.Left, buttonRadius = 10,
            arcRadius = 50f, currentArcRadius = 50f,
            expected = emptyList()
        ),
        CalculatePointsFunTestCase(
            left = 0, top = 0, right = -200, bottom = -200,
            buttonsNumber = 3, arcPosition = ArcPosition.Left, buttonRadius = 10,
            arcRadius = 50f, currentArcRadius = 50f,
            expected = emptyList()
        ),CalculatePointsFunTestCase(
            left = -100, top = -300, right = -300, bottom = 400,
            buttonsNumber = 3, arcPosition = ArcPosition.Left, buttonRadius = 10,
            arcRadius = 50f, currentArcRadius = 5000f,
            expected = emptyList()
        )
    )

    private lateinit var helper: ArcFabMenuLayoutHelper

    @Before
    fun setUp() {
        helper = ArcFabMenuLayoutHelper()
    }

    @Test
    fun calculatePoints_ValidDataSet1_CalculatesCorrectly() {
        val actual = calculatePointsFuncValidDataSet[0].calculate(helper)
        assertEquals(calculatePointsFuncValidDataSet[0].expected, actual)
    }

    @Test
    fun calculatePoints_ValidDataSet2_CalculatesCorrectly() {
        val actual = calculatePointsFuncValidDataSet[1].calculate(helper)
        assertEquals(calculatePointsFuncValidDataSet[1].expected, actual)
    }

    @Test
    fun calculatePoints_ValidDataSet3_CalculatesCorrectly() {
        val actual = calculatePointsFuncValidDataSet[2].calculate(helper)
        assertEquals(calculatePointsFuncValidDataSet[2].expected, actual)
    }

    @Test
    fun calculatePoints_ValidDataSet4_CalculatesCorrectly() {
        val actual = calculatePointsFuncValidDataSet[3].calculate(helper)
        assertEquals(calculatePointsFuncValidDataSet[3].expected, actual)
    }

    @Test
    fun calculatePoints_ValidDataSet5_CalculatesCorrectly() {
        val actual = calculatePointsFuncValidDataSet[4].calculate(helper)
        assertEquals(calculatePointsFuncValidDataSet[4].expected, actual)
    }

    @Test
    fun calculatePoints_InvalidDataSet1_ThrowsException() {
        try {
            calculatePointsFuncInvalidDataSet[0].calculate(helper)
            assertFalse(true)
        } catch (e: IllegalArgumentException) {
            assertEquals("Arc radius can't be greater than width or height.", e.message)
        }
    }
    @Test
    fun calculatePoints_InvalidDataSet2_ThrowsException() {
        try {
            calculatePointsFuncInvalidDataSet[1].calculate(helper)
            assertTrue(false, "Expected IllegalArgumentException to be thrown.")
        } catch (e: IllegalArgumentException) {
            assertEquals("Current arc radius can't be greater than arc radius.", e.message)
        }
    }
    @Test
    fun calculatePoints_InvalidDataSet3_ThrowsException() {
        try {
            calculatePointsFuncInvalidDataSet[2].calculate(helper)
            assertTrue(false, "Expected IllegalArgumentException to be thrown.")
        } catch (e: IllegalArgumentException) {
            assertEquals("Width must be greater than zero.", e.message)
        }
    }
    @Test
    fun calculatePoints_InvalidDataSet4_ThrowsException() {
        try {
            calculatePointsFuncInvalidDataSet[3].calculate(helper)
            assertTrue(false, "Expected IllegalArgumentException to be thrown.")
        } catch (e: IllegalArgumentException) {
            assertEquals("Width must be greater than zero.", e.message)
        }
    }
    @Test
    fun calculatePoints_InvalidDataSet5_ThrowsException() {
        try {
            calculatePointsFuncInvalidDataSet[4].calculate(helper)
            assertTrue(false, "Expected IllegalArgumentException to be thrown.")
        } catch (e: IllegalArgumentException) {
            assertEquals("Width must be greater than zero.", e.message)
        }
    }

    @Test
    fun calculateArcRadius_ValidArguments_DoesNotCrash() {
        val actual = helper.calculateArcRadius(100, 200, 50)
        val expected = 45f
        assertEquals(expected, actual)
    }

    @Test
    fun calculateArcRadius_NegativeNumbers_ThrowsException() {
        try {
            helper.calculateArcRadius(-10, 1, 1)
            assertTrue(false, "Expected IllegalArgumentException to be thrown.")
        } catch (e: IllegalArgumentException) {
            assertEquals("Width must be greater than zero.", e.message)
        }
        try {
            helper.calculateArcRadius(1, -10, 1)
            assertTrue(false, "Expected IllegalArgumentException to be thrown.")
        } catch (e: IllegalArgumentException) {
            assertEquals("Height must be greater than zero.", e.message)
        }
        try {
            helper.calculateArcRadius(1, 1, -10)
            assertTrue(false, "Expected IllegalArgumentException to be thrown.")
        } catch (e: IllegalArgumentException) {
            assertEquals("Button size must be greater than zero.", e.message)
        }
    }

    @Test
    fun calculateArcRadius_AllZeros_ThrowsException() {
        try {
            helper.calculateArcRadius(0, 1, 1)
            assertTrue(false, "Expected IllegalArgumentException to be thrown.")
        } catch (e: IllegalArgumentException) {
            assertEquals("Width must be greater than zero.", e.message)
        }
        try {
            helper.calculateArcRadius(1, 0, 1)
            assertTrue(false, "Expected IllegalArgumentException to be thrown.")
        } catch (e: IllegalArgumentException) {
            assertEquals("Height must be greater than zero.", e.message)
        }
        try {
            helper.calculateArcRadius(1, 1, 0)
            assertTrue(false, "Expected IllegalArgumentException to be thrown.")
        } catch (e: IllegalArgumentException) {
            assertEquals("Button size must be greater than zero.", e.message)
        }
    }
}