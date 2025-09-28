package com.calmperson.cellularengine.domain.scene.simulation.bounds

import com.calmperson.cellularengine.adapter.CoordinateAdapter.pack
import com.calmperson.cellularengine.domain.scene.quadtree.Rectangle
import com.calmperson.cellularengine.domain.simulation.socket.SimulationSocketSide

public abstract class SimulationBounds(
    id: Short,
    centerX: Int, centerY: Int,
    left: Int, top: Int, right: Int, bottom: Int
) : Rectangle(id.toInt(), centerX, centerY, left, top, right, bottom) {

    public val simulationId: Short
        get() = id.toShort()
    public val centerChunkX: Int
        get() = centerX
    public val centerChunkY: Int
        get() = centerY
    public val leftChunk: Int
        get() = left
    public val topChunk: Int
        get() = top
    public val rightChunk: Int
        get() = right
    public val bottomChunk: Int
        get() = bottom

    public fun positionForSide(side: SimulationSocketSide): Long {
        return when (side) {
            SimulationSocketSide.LEFT -> pack(left - 1, (top + bottom) / 2)
            SimulationSocketSide.TOP -> pack((left + right) / 2, top + 1)
            SimulationSocketSide.RIGHT -> pack(right + 1, (top + bottom) / 2)
            SimulationSocketSide.BOTTOM -> pack((left + right) / 2, bottom - 1)
        }
    }

    public override fun copy(): SimulationBounds {
        return object : SimulationBounds(
            simulationId,
            centerChunkX, centerChunkY,
            leftChunk, topChunk, rightChunk, bottomChunk
        ) { }
    }


    override fun toString(): String {
        return "SimulationBounds(" +
                "simulationId=$simulationId," +
                " centerChunkX=$centerChunkX, centerChunkY=$centerChunkY," +
                " leftChunk=$leftChunk, topChunk=$topChunk, rightChunk=$rightChunk, bottomChunk=$bottomChunk," +
                " width=$width, height=$height" +
                ")"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as SimulationBounds

        if (simulationId != other.simulationId) return false
        if (centerChunkX != other.centerChunkX) return false
        if (centerChunkY != other.centerChunkY) return false
        if (leftChunk != other.leftChunk) return false
        if (topChunk != other.topChunk) return false
        if (rightChunk != other.rightChunk) return false
        if (bottomChunk != other.bottomChunk) return false

        return true
    }

    override fun hashCode(): Int {
        var result = simulationId.toInt()
        result = 31 * result + centerChunkX
        result = 31 * result + centerChunkY
        result = 31 * result + leftChunk
        result = 31 * result + topChunk
        result = 31 * result + rightChunk
        result = 31 * result + bottomChunk

        return result
    }
}