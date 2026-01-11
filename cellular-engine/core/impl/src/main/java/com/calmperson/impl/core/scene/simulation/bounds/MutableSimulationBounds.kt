package com.calmperson.impl.core.scene.simulation.bounds

import com.calmperson.api.core.Constants.CHUNK_SIZE
import com.calmperson.api.core.Constants.CHUNK_SIZE_LOG2
import com.calmperson.api.core.scene.SimulationBounds
import com.calmperson.impl.core.scene.Box
import java.util.UUID
import kotlin.math.ceil

public class MutableSimulationBounds : Box, SimulationBounds {

    override val simulationId: UUID
        get() = id

    public constructor(
        id: UUID,
        left: Int, top: Int, right: Int, bottom: Int
    ) : super(id, left, top, right, bottom)

    public companion object {

        public fun of(
            simulationId: UUID, worldX: Int, worldY: Int, width: Int, height: Int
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

        public fun of(bounds: SimulationBounds): MutableSimulationBounds {
            return MutableSimulationBounds(bounds.simulationId, bounds.left, bounds.top, bounds.right, bounds.bottom)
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
            left, top, right, bottom
        )
    }

    override fun toString(): String {
        return "SimulationBounds(" +
                "simulationId=$simulationId," +
                " centerChunkX=${centerX}, centerChunkY=${centerY}," +
                " leftChunk=${left}, topChunk=${top}, rightChunk=${right}, bottomChunk=${bottom}," +
                " width=${width}, height=${height}" +
                ")"
    }

}