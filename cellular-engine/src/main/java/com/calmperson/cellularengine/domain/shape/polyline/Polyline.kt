package com.calmperson.cellularengine.domain.shape.polyline

import com.calmperson.cellularengine.domain.shape.Rectangle
import it.unimi.dsi.fastutil.objects.ObjectArrayList

public class Polyline : Rectangle {

    public class Segment(
        public val startX: Int,
        public val startY: Int,
        public val endX: Int,
        public val endY: Int,
        public val type: SegmentType,
    ) {

        public enum class SegmentType {
            LINE_HORIZONTAL,
            LINE_VERTICAL,
            ARC_TOP_LEFT,
            ARC_TOP_RIGHT,
            ARC_BOTTOM_LEFT,
            ARC_BOTTOM_RIGHT;

        }

        public fun copy(): Segment {
            return Segment(startX, startY, endX, endY, type)
        }

    }

    public companion object {

        public fun of(id: Long, segments: ObjectArrayList<Segment>, minX: Int, minY: Int, maxX: Int, maxY: Int): Polyline {
            return Polyline(id, minX, maxY, maxX, minY, segments)
        }

    }

    public val segments: ObjectArrayList<Segment>

    private constructor(
        id: Long, left: Int, top: Int, right: Int, bottom: Int, segments: ObjectArrayList<Segment>,
    ) : super(id, left, top, right, bottom) {
        this.segments = segments
    }

    override fun copy(): Rectangle {
        val segments = ObjectArrayList<Segment>(this.segments.size)

        var i = 0
        while (i < this.segments.size) {
            segments.add(this.segments[i].copy())
            i++
        }

        return Polyline(id, left, top, right, bottom, segments)
    }
}