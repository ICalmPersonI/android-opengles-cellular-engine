package com.calmperson.cellularengine.domain.simulation.bounds

import com.calmperson.cellularengine.Constants
import com.calmperson.cellularengine.Constants.CHUNK_SIZE
import kotlin.math.ceil

public class MutableSimulationBounds private constructor(
    id: Short,
    x: Int, y: Int,
    left: Int, top: Int, right: Int, bottom: Int,
    layer: Short
) :  SimulationBounds(
    id,
    x, y,
    left, top, right, bottom,
    layer
) {

    public companion object {

        public fun of(
            simulationId: Short = -1,
            worldX: Int = 0, worldY: Int = 0,
            width: Int = 0, height: Int = 0,
            layer: Short
        ): MutableSimulationBounds {
            val centerChunkX: Int = worldX shr Constants.CHUNK_SIZE_LOG_2
            val centerChunkY: Int = worldY shr Constants.CHUNK_SIZE_LOG_2

            val widthInChunks = ceil(width / CHUNK_SIZE.toDouble()).toInt()
            val heightInChunks = ceil(height / CHUNK_SIZE.toDouble()).toInt()

            val leftBound = getLeftChunk(centerChunkX, widthInChunks)
            val bottomBound = getBottomChunk(centerChunkY, heightInChunks)
            val rightBound = getRightChunk(leftBound, widthInChunks)
            val topBound = getTopChunk(bottomBound, heightInChunks)

            return MutableSimulationBounds(
                simulationId,
                centerChunkX, centerChunkY,
                leftBound, topBound, rightBound, bottomBound,
                layer
            )
        }

        private fun getLeftChunk(centerChunkX: Int, widthInChunks: Int): Int {
            return centerChunkX - (widthInChunks / 2)
        }

        private fun getTopChunk(bottomBound: Int, heighInChunks: Int): Int {
            return bottomBound + heighInChunks - 1
        }

        private fun getRightChunk(leftBound: Int, widthInChunks: Int): Int {
            return leftBound + widthInChunks - 1
        }

        private fun getBottomChunk(centerChunkY: Int, heighInChunks: Int): Int {
            return centerChunkY - (heighInChunks / 2)
        }
    }

    public fun update(
        worldX: Int, worldY: Int,
        layer: Short
    ) {
        val centerChunkX: Int = worldX shr Constants.CHUNK_SIZE_LOG_2
        val centerChunkY: Int = worldY shr Constants.CHUNK_SIZE_LOG_2

        val leftBound = getLeftChunk(centerChunkX, width)
        val bottomBound = getBottomChunk(centerChunkY, height)
        val rightBound = getRightChunk(leftBound, width)
        val topBound = getTopChunk(bottomBound, height)

        replace(
            centerChunkX, centerChunkY,
            leftBound, topBound, rightBound, bottomBound,
            layer
        )
    }

    public fun update(bounds: MutableSimulationBounds) {
        replace(
            bounds.centerChunkX, bounds.centerChunkY,
            bounds.leftChunk, bounds.topChunk, bounds.rightChunk, bounds.bottomChunk,
            bounds.simulationLayer
        )
    }

    public fun replace(
        centerChunkX: Int, centerChunkY: Int,
        leftChunk: Int, topChunk: Int, rightChunk: Int, bottomChunk: Int,
        layer: Short
    ) {
        this.x = centerChunkX
        this.y = centerChunkY
        this.left = leftChunk
        this.top = topChunk
        this.right = rightChunk
        this.bottom = bottomChunk
        this.width = rightChunk - leftChunk + 1
        this.height = topChunk - bottomChunk + 1
        this.layer = layer
    }

    public fun asImmutable(): SimulationBounds {
        return SimulationBounds.of(
            this.id,
            this.x, this.y,
            this.left, this.top, this.right, this.bottom,
            this.layer
        )
    }

    override fun copy(): MutableSimulationBounds {
        return MutableSimulationBounds(
            simulationId,
            centerChunkX, centerChunkY,
            leftChunk, topChunk, rightChunk, bottomChunk,
            simulationLayer
        )
    }

}