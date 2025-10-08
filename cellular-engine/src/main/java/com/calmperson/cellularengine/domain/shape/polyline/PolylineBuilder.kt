package com.calmperson.cellularengine.domain.shape.polyline

import com.calmperson.cellularengine.adapter.CoordinateAdapter
import com.calmperson.cellularengine.domain.shape.polyline.Polyline.Segment.SegmentType
import com.calmperson.cellularengine.domain.shape.polyline.Polyline.Segment.SegmentType.ARC_BOTTOM_LEFT
import com.calmperson.cellularengine.domain.shape.polyline.Polyline.Segment.SegmentType.ARC_BOTTOM_RIGHT
import com.calmperson.cellularengine.domain.shape.polyline.Polyline.Segment.SegmentType.ARC_TOP_LEFT
import com.calmperson.cellularengine.domain.shape.polyline.Polyline.Segment.SegmentType.ARC_TOP_RIGHT
import com.calmperson.cellularengine.domain.shape.polyline.Polyline.Segment.SegmentType.LINE_HORIZONTAL
import com.calmperson.cellularengine.domain.shape.polyline.Polyline.Segment.SegmentType.LINE_VERTICAL
import it.unimi.dsi.fastutil.longs.LongArrayList
import it.unimi.dsi.fastutil.objects.ObjectArrayList

public object PolylineBuilder {

    private enum class Direction {
        UP, DOWN, LEFT, RIGHT;

        companion object {
            fun Direction.isVertical(): Boolean {
                return this == UP || this == DOWN
            }

            fun fromDirections(prevDir: Direction, nextDir: Direction): SegmentType? {
                if (prevDir == nextDir) return if (prevDir.isVertical()) LINE_VERTICAL else LINE_HORIZONTAL

                if (prevDir == UP && nextDir == RIGHT) return ARC_BOTTOM_RIGHT
                if (prevDir == UP && nextDir == LEFT) return ARC_BOTTOM_LEFT

                if (prevDir == DOWN && nextDir == RIGHT) return ARC_TOP_RIGHT
                if (prevDir == DOWN && nextDir == LEFT) return ARC_TOP_LEFT

                if (prevDir == LEFT && nextDir == UP) return ARC_TOP_RIGHT
                if (prevDir == LEFT && nextDir == DOWN) return ARC_BOTTOM_RIGHT

                if (prevDir == RIGHT && nextDir == UP) return ARC_TOP_LEFT
                if (prevDir == RIGHT && nextDir == DOWN) return ARC_BOTTOM_LEFT

                return null
            }
        }


    }

    public fun build(points: LongArrayList): ObjectArrayList<Polyline.Segment> {
        val segments = ObjectArrayList<Polyline.Segment>()

        val size = points.size
        if (size < 3) return segments

        var index = 1
        while (index < size - 1) {
            val prevX = CoordinateAdapter.getX(points.getLong(index - 1))
            val prevY = CoordinateAdapter.getY(points.getLong(index - 1))
            val currX = CoordinateAdapter.getX(points.getLong(index))
            val currY = CoordinateAdapter.getY(points.getLong(index))
            val nextX = CoordinateAdapter.getX(points.getLong(index + 1))
            val nextY = CoordinateAdapter.getY(points.getLong(index + 1))

            val currentDirection: Direction = determineCurrentDirection(prevX, prevY, currX, currY)
            val newDirection: Direction = determineNewDirection(currX, currY, nextX, nextY)

            val segmentType: SegmentType? = Direction.fromDirections(currentDirection, newDirection)

            if (segmentType == null) {
                index++
                continue
            }

            segments.add(Polyline.Segment(currX, currY, currX, currY, segmentType))

            index++
        }

        return segments
    }

    private fun determineCurrentDirection(
        prevX: Int, prevY: Int, currX: Int, currY: Int,
    ): Direction {
        return if (currX > prevX) Direction.RIGHT
        else if (currX < prevX) Direction.LEFT
        else if (currY < prevY) Direction.DOWN
        else Direction.UP
    }

    private fun determineNewDirection(
        currX: Int, currY: Int, nextX: Int, nextY: Int,
    ): Direction {
        return if (nextX > currX) Direction.RIGHT
        else if (nextX < currX) Direction.LEFT
        else if (nextY < currY) Direction.DOWN
        else Direction.UP
    }
}