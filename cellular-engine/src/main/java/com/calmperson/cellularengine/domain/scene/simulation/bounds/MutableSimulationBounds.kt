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
            val top = bottom + heightInChunks
            val right = left + widthInChunks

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

        val left = centerChunkX - (width / 2)
        val bottom = centerChunkY - (height / 2)
        val top = bottom + height
        val right = left + width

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