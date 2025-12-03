package com.calmperson.core.scene.simulation.bounds

import com.calmperson.api.Constants.CHUNK_SIZE
import com.calmperson.api.Constants.CHUNK_SIZE_LOG2
import com.calmperson.api.simulation.SimulationBounds
import com.calmperson.core.shape.Box
import kotlin.math.ceil

public class MutableSimulationBounds : Box<MutableSimulationBounds>, SimulationBounds {

    override val simulationId: Short
        get() = id.toShort()

    private constructor(
        id: Short,
        left: Int, top: Int, right: Int, bottom: Int
    ) : super(id.toLong(), left, top, right, bottom)

    public companion object {

        public fun of(
            simulationId: Short, worldX: Int, worldY: Int, width: Int, height: Int
        ): MutableSimulationBounds {
            val centerChunkX: Int = worldX shr CHUNK_SIZE_LOG2
            val centerChunkY: Int = worldY shr CHUNK_SIZE_LOG2

            val widthInChunks = ceil(width / CHUNK_SIZE.toDouble()).toInt()
            val heightInChunks = ceil(height / CHUNK_SIZE.toDouble()).toInt()

            val left = centerChunkX - (widthInChunks / 2)
            val bottom = centerChunkY - (heightInChunks / 2)
            val top = bottom + heightInChunks - 1
            val right = left + widthInChunks - 1

            return MutableSimulationBounds(
                simulationId,
                left, top, right, bottom
            )
        }
    }

    public fun moveTo(worldX: Int, worldY: Int, width: Int, height: Int) {
        val centerChunkX: Int = worldX shr CHUNK_SIZE_LOG2
        val centerChunkY: Int = worldY shr CHUNK_SIZE_LOG2

        val widthInChunks = ceil(width / CHUNK_SIZE.toDouble()).toInt()
        val heightInChunks = ceil(height / CHUNK_SIZE.toDouble()).toInt()

        val left = centerChunkX - (widthInChunks / 2)
        val bottom = centerChunkY - (heightInChunks / 2)
        val top = bottom + heightInChunks - 1
        val right = left + widthInChunks - 1

        update(left, top, right, bottom)
    }

    public override fun copy(): MutableSimulationBounds {
        return MutableSimulationBounds(
            simulationId,
            getLeft(), getTop(), getRight(), getBottom()
        )
    }

    override fun toString(): String {
        return "SimulationBounds(" +
                "simulationId=$simulationId," +
                " centerChunkX=${getCenterX()}, centerChunkY=${getCenterY()}," +
                " leftChunk=${getLeft()}, topChunk=${getTop()}, rightChunk=${getRight()}, bottomChunk=${getBottom()}," +
                " width=${getWidth()}, height=${getHeight()}" +
                ")"
    }

}