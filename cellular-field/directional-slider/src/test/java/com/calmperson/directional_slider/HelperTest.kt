package com.calmperson.directional_slider

import com.calmperson.directional_slider.Helper.snapToStep
import com.calmperson.directional_slider.Helper.textSizeBinarySearch
import com.calmperson.directional_slider.metrics.ViewMetrics
import org.junit.Test
import kotlin.Float
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class HelperTest {

    private data class SnapToStepTestCase(
        val progress: Float,
        val min: Float,
        val max: Float,
        val step: Float,
        val expected: Float = 0f,
    )

    private data class TextSizeBinarySearchTestCase(
        val min: Float,
        val max: Float,
        val evaluateTextSize: (Float) -> Float,
        val expected: Float = 0f
    )

    private val snapToStepTestCasesGreen = arrayOf(
        SnapToStepTestCase(progress = 0.1f, min = 1f, max = 10f, step = 1f, expected = 2f),
        SnapToStepTestCase(progress = 0.5f, min = -100f, max = 2000f, step = 25f, expected = 950.0f),
        SnapToStepTestCase(progress = ViewMetrics.MAX_PROGRESS + 1f, min = 1f, max = 10f, step = 1f, expected = 10f),
        SnapToStepTestCase(progress = ViewMetrics.MIN_PROGRESS - 1f, min = 1f, max = 10f, step = 1f, expected = 1f),
    )

    private val snapToStepTestCasesRed = arrayOf(
        SnapToStepTestCase(progress = 0.5f, min = 20f, max = 40f, step = -1f),
        SnapToStepTestCase(progress = 0.2f, min = 20f, max = 40f, step = 0f),
        SnapToStepTestCase(progress = 0.1f, min = 20f, max = 20f, step = 1f),
        SnapToStepTestCase(progress = 1f, min = 20f, max = 40f, step = 50f)
    )

    private val textSizeBinarySearchTestCasesGreen = arrayOf(
        TextSizeBinarySearchTestCase(
            min = 1f, max = 200f, evaluateTextSize = { mid -> mid * 0.5f }, expected = 199.71875f
        ),
        TextSizeBinarySearchTestCase(
            min = -200f, max = 2000f, evaluateTextSize = { mid -> mid * 4f }, expected = 499.67163f
        ),
        TextSizeBinarySearchTestCase(
            min = -10000f, max = 222200f, evaluateTextSize = { mid -> mid * 0.2f }, expected = 222199.61f
        ),
        TextSizeBinarySearchTestCase(
            min = 99999f, max = 100999f, evaluateTextSize = { mid -> mid * 44f }, expected = 99999.0f
        ),
        TextSizeBinarySearchTestCase(
            min = 25f, max = 0f, evaluateTextSize = { mid -> mid * 10f }, expected = 25.0f
        ),
    )

    @Test
    fun snapToStep_GreenCases_ReturnsExpectedResult() {
        for (case in snapToStepTestCasesGreen) {
            val (progress, min, max, step, expected) = case
            val actual = snapToStep(progress, min, max, step)
            assertEquals(expected, actual, "Failed on: $case")
        }
    }

    @Test
    fun snapToStep_RedCases_ThrowsException() {
        for (case in snapToStepTestCasesRed) {
            assertFailsWith<IllegalArgumentException>("Expected exception for: $case") {
                val (progress, min, max, step, _) = case
                snapToStep(progress, min, max, step)
            }
        }
    }

    @Test
    fun textSizeBinarySearch_GreenCases_ReturnsExpectedResult() {
        for (case in textSizeBinarySearchTestCasesGreen) {
            val (min, max, evaluateTextSize, expected) = case
            val actual = textSizeBinarySearch(min, max, evaluateTextSize)
            assertEquals(expected, actual, "Failed on: $case")
        }
    }

}