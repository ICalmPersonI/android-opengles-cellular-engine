package com.calmperson.cellularengine.domain.scene.simulation.bounds

import com.calmperson.cellularengine.Constants
import com.calmperson.cellularengine.Constants.CHUNK_SIZE
import kotlin.math.ceil

public class MutableSimulationBounds : SimulationBounds {

    private constructor(
        id: Short,
        centerX: Int, centerY: Int,
        left: Int, top: Int, right: Int, bottom: Int
    ) : super(id, centerX, centerY, left, top, right, bottom)

    public companion object {

        public fun of(
            simulationId: Short, worldX: Int, worldY: Int, width: Int, height: Int
        ): MutableSimulationBounds {
            val centerChunkX: Int = worldX shr Constants.CHUNK_SIZE_LOG_2
            val centerChunkY: Int = worldY shr Constants.CHUNK_SIZE_LOG_2

            val widthInChunks = ceil(width / CHUNK_SIZE.toDouble()).toInt()
            val heightInChunks = ceil(height / CHUNK_SIZE.toDouble()).toInt()

            val left = centerChunkX - (widthInChunks / 2)
            val bottom = centerChunkY - (heightInChunks / 2)
            val top = bottom + heightInChunks - 1
            val right = left + widthInChunks - 1

            return MutableSimulationBounds(
                simulationId,
                centerChunkX, centerChunkY,
                left, top, right, bottom
            )
        }
    }

    public fun edit(worldX: Int, worldY: Int, width: Int = this.width, height: Int = this.height) {
        val centerChunkX: Int = worldX shr Constants.CHUNK_SIZE_LOG_2
        val centerChunkY: Int = worldY shr Constants.CHUNK_SIZE_LOG_2

        val left = centerChunkX - (this.width / 2)
        val bottom = centerChunkY - (this.height / 2)
        val top = bottom + this.height - 1
        val right = left + this.width - 1

        this.centerX = centerChunkX
        this.centerY = centerChunkY

        this.left = left
        this.top = top
        this.right = right
        this.bottom = bottom

        this.width = width
        this.height = height
    }

}