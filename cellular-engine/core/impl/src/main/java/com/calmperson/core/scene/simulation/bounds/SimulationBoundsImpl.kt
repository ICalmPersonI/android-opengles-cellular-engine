package com.calmperson.core.scene.simulation.bounds

import com.calmperson.api.simulation.SimulationBounds
import com.calmperson.core.shape.Box

public abstract class SimulationBoundsImpl(
    id: Short,
    left: Int, top: Int, right: Int, bottom: Int
) : Box(id.toLong(), left, top, right, bottom), SimulationBounds {

    public override val simulationId: Short
        get() = id.toShort()

    public override fun copy(): SimulationBoundsImpl {
        return object : SimulationBoundsImpl(
            simulationId,
            getLeft(), getTop(), getRight(), getBottom()
        ) { }
    }

    override fun toString(): String {
        return "SimulationBounds(" +
                "simulationId=$simulationId," +
                " centerChunkX=${getCenterX()}, centerChunkY=${getCenterY()}," +
                " leftChunk=${getLeft()}, topChunk=${getTop()}, rightChunk=${getRight()}, bottomChunk=${getBottom()}," +
                " width=${getWidth()}, height=${getHeight()}" +
                ")"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as SimulationBoundsImpl

        if (simulationId != other.simulationId) return false
        if (getCenterX() != other.getCenterX()) return false
        if (getCenterY() != other.getCenterY()) return false
        if (getLeft() != other.getLeft()) return false
        if (getTop() != other.getTop()) return false
        if (getRight() != other.getRight()) return false
        if (getBottom() != other.getBottom()) return false

        return true
    }

    override fun hashCode(): Int {
        var result = simulationId.toInt()
        result = 31 * result + getCenterX()
        result = 31 * result + getCenterY()
        result = 31 * result + getLeft()
        result = 31 * result + getTop()
        result = 31 * result + getRight()
        result = 31 * result + getBottom()

        return result
    }
}