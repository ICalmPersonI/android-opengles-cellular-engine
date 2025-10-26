package com.calmperson.cellularengine.domain.scene.simulation.bounds

import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid
import kotlin.math.ceil

public class MutableSimulationBounds : SimulationBounds {

    private constructor(
        id: Short,
        left: Int, top: Int, right: Int, bottom: Int
    ) : super(id,left, top, right, bottom)

    public companion object {

        public fun of(
            simulationId: Short, worldX: Int, worldY: Int, width: Int, height: Int
        ): MutableSimulationBounds {
            val centerChunkX: Int = worldX shr SpatialGrid.CHUNK_SIZE_LOG_2
            val centerChunkY: Int = worldY shr SpatialGrid.CHUNK_SIZE_LOG_2

            val widthInChunks = ceil(width / SpatialGrid.CHUNK_SIZE.toDouble()).toInt()
            val heightInChunks = ceil(height / SpatialGrid.CHUNK_SIZE.toDouble()).toInt()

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
        val centerChunkX: Int = worldX shr SpatialGrid.CHUNK_SIZE_LOG_2
        val centerChunkY: Int = worldY shr SpatialGrid.CHUNK_SIZE_LOG_2

        val widthInChunks = ceil(width / SpatialGrid.CHUNK_SIZE.toDouble()).toInt()
        val heightInChunks = ceil(height / SpatialGrid.CHUNK_SIZE.toDouble()).toInt()

        val left = centerChunkX - (widthInChunks / 2)
        val bottom = centerChunkY - (heightInChunks / 2)
        val top = bottom + heightInChunks - 1
        val right = left + widthInChunks - 1

        update(left, top, right, bottom)

        this.left = left
        this.top = top
        this.right = right
        this.bottom = bottom
    }

}