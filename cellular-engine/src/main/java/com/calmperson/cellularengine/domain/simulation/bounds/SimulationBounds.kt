package com.calmperson.cellularengine.domain.simulation.bounds

import com.calmperson.cellularengine.domain.quadtree.Rectangle

public abstract class SimulationBounds(
    id: Short,
    x: Int, y: Int,
    left: Int, top: Int, right: Int, bottom: Int,
    layer: Short
) : Rectangle(
    id,
    x, y,
    left, top, right, bottom,
    layer
) {

    public val simulationId: Short
        get() = id
    public val centerChunkX: Int
        get() = x
    public val centerChunkY: Int
        get() = y
    public val leftChunk: Int
        get() = left
    public val topChunk: Int
        get() = top
    public val rightChunk: Int
        get() = right
    public val bottomChunk: Int
        get() = bottom
    public val simulationLayer: Short
        get() = layer

    public companion object {
        public fun of(
            simulationId: Short,
            centerChunkX: Int, centerChunkY: Int,
            startChunk: Int, topChunk: Int, endChunk: Int, bottomChunk: Int,
            simulationLayer: Short
        ): SimulationBounds {
            return object : SimulationBounds(
                simulationId,
                centerChunkX, centerChunkY,
                startChunk, topChunk, endChunk, bottomChunk,
                simulationLayer
            ) { }
        }
    }

    public override fun copy(): SimulationBounds {
        return of(
            simulationId,
            centerChunkX, centerChunkY,
            leftChunk, topChunk, rightChunk, bottomChunk,
            simulationLayer
        )
    }


    override fun toString(): String {
        return "SimulationBounds(" +
                "simulationId=$simulationId," +
                " centerChunkX=$centerChunkX, centerChunkY=$centerChunkY," +
                " leftChunk=$leftChunk, topChunk=$topChunk, rightChunk=$rightChunk, bottomChunk=$bottomChunk," +
                " width=$width, height=$height," +
                " layer=$simulationLayer" +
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
        if (simulationLayer != other.simulationLayer) return false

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
        result = 31 * result + simulationLayer
        return result
    }
}