package com.calmperson.cellularengine.domain.scene.simulation.connection

import com.calmperson.cellularengine.domain.scene.quadtree.Rectangle

public class SimulationConnectionSegment(
    id: Int,
    x: Int, y: Int,
    public val segmentType: SegmentType,
) : Rectangle(id, x, y, x, y, x, y) {

    public val x: Int
        get() = centerX
    public val y: Int
        get() = centerY

    public enum class SegmentType {
        LINE_HORIZONTAL,
        LINE_VERTICAL,
        ARC_TOP_LEFT,
        ARC_TOP_RIGHT,
        ARC_BOTTOM_LEFT,
        ARC_BOTTOM_RIGHT
    }

    override fun copy(): Rectangle {
        return SimulationConnectionSegment(id, centerX, centerY, segmentType)
    }

}