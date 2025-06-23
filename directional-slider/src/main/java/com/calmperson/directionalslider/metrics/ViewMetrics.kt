package com.calmperson.directionalslider.metrics

import com.calmperson.directionalslider.Utils.percent
import kotlin.math.min


internal sealed class ViewMetrics {

    companion object {
        const val MIN_PROGRESS = 0f
        const val MAX_PROGRESS = 1f

        private const val TRACK_ACTIVE_MIN_STEP_SCALE = 0.2f

        private const val THUMB_RADIUS_SCALE = 0.6f
    }

    abstract val MIN_WIDTH: Int
    abstract val MIN_HEIGHT: Int

    fun baseSize(
        h: Int, w: Int,
        paddingStart: Int, paddingTop: Int, paddingEnd: Int, paddingBottom: Int
    ): Bounds {
        return Bounds(
            start = paddingStart.toFloat(),
            top = paddingTop.toFloat(),
            end = w - paddingEnd.toFloat(),
            bottom = h - paddingBottom.toFloat(),
        )
    }
    fun trackActiveSize(bounds: Bounds): Bounds {
        return Bounds(
            start = bounds.start,
            top = bounds.top,
            end = bounds.end,
            bottom = bounds.bottom
        )
    }

    abstract fun trackBaseSize(h: Int, w: Int, paddingStart: Int, paddingTop: Int, paddingEnd: Int, paddingBottom: Int): Bounds
    abstract fun trackActiveMinStepSize(bounds: Bounds): Float
    abstract fun calculateProgress(axis: Float, bounds: Bounds, offset: Float): Float
    abstract fun calculateTrackBoundsByProgress(bounds: Bounds, progress: Float, offset: Float): Bounds
    abstract fun thumbPosition(bounds: Bounds, center: Float, minAvailableSpace: Float): Triple<Float, Float, Float>

    class Vertical : ViewMetrics() {

        companion object {
            private const val TRACK_BASE_LEFT_SCALE = 0.2f
            private const val TRACK_BASE_TOP_SCALE = 0.05f
            private const val TRACK_BASE_END_SCALE = 0.2f
            private const val TRACK_BASE_BOTTOM_SCALE = 0.15f
        }

        override val MIN_WIDTH: Int = 80 //dp
        override val MIN_HEIGHT: Int = 500 //dp

        override fun trackBaseSize(
            h: Int, w: Int,
            paddingStart: Int, paddingTop: Int, paddingEnd: Int, paddingBottom: Int
        ): Bounds {
            return Bounds(
                start = paddingStart + w * TRACK_BASE_LEFT_SCALE,
                top = paddingTop + h * TRACK_BASE_TOP_SCALE,
                end = (w - paddingEnd) - w * TRACK_BASE_END_SCALE,
                bottom = (h - paddingBottom) - h * TRACK_BASE_BOTTOM_SCALE
            )
        }

        override fun trackActiveMinStepSize(bounds: Bounds): Float {
            return min(bounds.height * TRACK_ACTIVE_MIN_STEP_SCALE, bounds.width)
        }

        override fun calculateProgress(axis: Float, bounds: Bounds, offset: Float): Float {
            return (1f - (axis - bounds.top).percent(bounds.height - offset)).coerceIn(MIN_PROGRESS, MAX_PROGRESS)
        }

        override fun calculateTrackBoundsByProgress(
            bounds: Bounds, progress: Float, offset: Float
        ): Bounds {
            return bounds.copy(top = bounds.bottom - (bounds.height - offset) * progress - offset)
        }

        override fun thumbPosition(
            bounds: Bounds,
            center: Float,
            minAvailableSpace: Float
        ): Triple<Float, Float, Float> {
            val thumbRadius = min(minAvailableSpace / 2f, bounds.width / 2f)
            val x = center
            val y = bounds.top + thumbRadius
            return Triple(x, y, thumbRadius * THUMB_RADIUS_SCALE)
        }

    }

    class Horizontal : ViewMetrics() {

        companion object {
            private const val TRACK_BASE_LEFT_SCALE = 0.05f
            private const val TRACK_BASE_TOP_SCALE = 0.2f
            private const val TRACK_BASE_END_SCALE = 0.15f
            private const val TRACK_BASE_BOTTOM_SCALE = 0.2f
        }

        override val MIN_WIDTH: Int = 300 //dp
        override val MIN_HEIGHT: Int = 80 //dp

        override fun trackBaseSize(
            h: Int, w: Int,
            paddingStart: Int, paddingTop: Int, paddingEnd: Int, paddingBottom: Int
        ): Bounds {
            return Bounds(
                start = paddingStart + w * TRACK_BASE_LEFT_SCALE,
                top = paddingTop + h * TRACK_BASE_TOP_SCALE,
                end = (w - paddingEnd) - w * TRACK_BASE_END_SCALE,
                bottom = (h - paddingBottom) - h * TRACK_BASE_BOTTOM_SCALE
            )
        }

        override fun trackActiveMinStepSize(bounds: Bounds): Float {
            return min(bounds.width * TRACK_ACTIVE_MIN_STEP_SCALE, bounds.height)
        }

        override fun calculateProgress(axis: Float, bounds: Bounds, offset: Float): Float {
            return (1f - (axis - bounds.start).percent(bounds.width - offset)).coerceIn(MIN_PROGRESS, MAX_PROGRESS)
        }

        override fun calculateTrackBoundsByProgress(
            bounds: Bounds, progress: Float, offset: Float
        ): Bounds {
            return bounds.copy(start = bounds.end - (bounds.width - offset) * progress - offset)
        }

        override fun thumbPosition(
            bounds: Bounds,
            center: Float,
            minAvailableSpace: Float
        ): Triple<Float, Float, Float> {
            val thumbRadius = min(minAvailableSpace / 2f, bounds.height / 2f)
            val x = bounds.start + thumbRadius
            val y = center
            return Triple(x, y, thumbRadius * THUMB_RADIUS_SCALE)
        }

    }
}