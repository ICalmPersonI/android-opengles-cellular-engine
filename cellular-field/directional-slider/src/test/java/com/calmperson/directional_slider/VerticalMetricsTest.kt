package com.calmperson.directional_slider

import com.calmperson.directional_slider.metrics.Bounds
import com.calmperson.directional_slider.metrics.ViewMetrics
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals


/**
 * Tests are designed to capture the expected geometry.
 * They ensure UI stability and allow for early detection of regressions.
 */
class VerticalMetricsTest {

    private lateinit var metrics: ViewMetrics.Vertical

    @Before
    fun setUp() {
        metrics = ViewMetrics.Vertical()
    }

    @Test
    fun baseSize_ReturnsExpectedResult() {
        val expected = Bounds(start = 10f, top = 10f, end = 190f, bottom = 90f)
        val actual = metrics.baseSize(
            h = 100,
            w = 200,
            paddingStart = 10,
            paddingTop = 10,
            paddingEnd = 10,
            paddingBottom = 10,
        )
        assertEquals(expected, actual)
    }

    @Test
    fun trackBaseSize_ReturnsExpectedResult() {
        val expected = Bounds(start = 60.0f, top = 15.0f, end = 140.0f, bottom = 75.0f)
        val actual = metrics.trackBaseSize(
            h = 100,
            w = 200,
            paddingStart = 10,
            paddingTop = 10,
            paddingEnd = 10,
            paddingBottom = 10,
        )
        assertEquals(expected, actual)
    }

    @Test
    fun trackActiveSize_ReturnsExpectedResult() {
        val expected = Bounds(start = 44.457f, top = 23.7586f, end = 457.55f, bottom = 355.345f)
        val actual = metrics.trackActiveSize(
            Bounds(
                start = 45.457f, top = 24.7586f, end = 456.55f, bottom = 354.345f
            )
        )
        assertEquals(expected, actual)
    }

    @Test
    fun trackActiveMinStepSize_ReturnsExpectedResult() {
        val expected = 65.91728f
        val actual = metrics.trackActiveMinStepSize(
            bounds = Bounds(start = 45.457f, top = 24.7586f, end = 456.55f, bottom = 354.345f)
        )
        assertEquals(expected, actual)
    }

    @Test
    fun calculateProgress_OutOfTopBounds_ReturnsMinProgressValue() {
        val expected = ViewMetrics.MAX_PROGRESS
        val bounds = Bounds(start = 45.457f, top = 24.7586f, end = 456.55f, bottom = 354.345f)
        val offset = 10f
        val actual = metrics.calculateProgress(
            axis = bounds.top - 20f + offset,
            bounds = bounds,
            offset = offset
        )
        assertEquals(expected, actual)
    }

    @Test
    fun calculateProgress_OutOfBottomBounds_ReturnsMaxProgressValue() {
        val expected = ViewMetrics.MIN_PROGRESS
        val bounds = Bounds(start = 45.457f, top = 24.7586f, end = 456.55f, bottom = 354.345f)
        val offset = 10f
        val actual = metrics.calculateProgress(
            axis = bounds.bottom + 10f + offset,
            bounds = bounds,
            offset = offset
        )
        assertEquals(expected, actual)
    }

    @Test
    fun calculateProgress_InBounds_ReturnsExpectedResult() {
        val expected = 0.45166188f
        val bounds = Bounds(start = 45.457f, top = 24.7586f, end = 456.55f, bottom = 354.345f)
        val offset = 10f
        val actual = metrics.calculateProgress(
            axis = 200f,
            bounds = bounds,
            offset = offset
        )
        assertEquals(expected, actual)
    }

    @Test
    fun calculateTrackBoundsByProgress_ReturnsExpectedResult() {
        val expected = Bounds(start = 45.457f, top = 302.38635f, end = 456.55f, bottom = 354.345f)
        val offset = 20f
        val actual = metrics.calculateTrackBoundsByProgress(
            currentBounds = Bounds(start = 45.457f, top = 200f, end = 456.55f, bottom = 354.345f),
            bounds = Bounds(start = 45.457f, top = 24.7586f, end = 456.55f, bottom = 354.345f),
            progress = 0.1f,
            offset = offset
        )
        assertEquals(expected, actual)
    }

    @Test
    fun thumbPosition_ReturnsExpectedResult() {
        val expected = Triple(205.5465f, 49.7586f, 15.000001f)
        val bounds = Bounds(start = 45.457f, top = 24.7586f, end = 456.55f, bottom = 354.345f)
        val actual = metrics.thumbPosition(
            bounds = bounds,
            center = bounds.width / 2,
            minAvailableSpace = 50f
        )
        assertEquals(expected, actual)
    }

}