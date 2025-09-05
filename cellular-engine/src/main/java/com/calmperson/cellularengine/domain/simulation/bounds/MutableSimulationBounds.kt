package com.calmperson.cellularengine.domain.simulation.bounds

import com.calmperson.cellularengine.Constants

public class MutableSimulationBounds private constructor(
    simulationId: Short,
    centerChunkX: Int, centerChunkY: Int,
    startChunk: Int, topChunk: Int, endChunk: Int, bottomChunk: Int,
) : SimulationBounds(
    simulationId,
    centerChunkX, centerChunkY,
    startChunk, topChunk, endChunk, bottomChunk
) {

    public companion object {

        public fun of(
            simulationId: Short = -1,
            centerWorldX: Int = 0, centerWorldY: Int = 0,
            widthInChunks: Int = 0, heightInChunks: Int = 0,
        ): MutableSimulationBounds {
            val centerChunkX: Int = centerWorldX shr Constants.CHUNK_SIZE_LOG_2
            val centerChunkY: Int = centerWorldY shr Constants.CHUNK_SIZE_LOG_2

            val startBound = getStartChunk(centerChunkX, widthInChunks)
            val bottomBound = getBottomChunk(centerChunkY, heightInChunks)
            val endBound = getEndChunk(startBound, widthInChunks)
            val topBound = getTopChunk(bottomBound, heightInChunks)

            return MutableSimulationBounds(
                simulationId,
                centerChunkX, centerChunkX,
                startBound, topBound, endBound, bottomBound
            )
        }

        private fun getStartChunk(centerChunkX: Int, widthInChunks: Int): Int {
            return centerChunkX - (widthInChunks / 2)
        }

        private fun getTopChunk(bottomBound: Int, heighInChunks: Int): Int {
            return bottomBound + heighInChunks - 1
        }

        private fun getEndChunk(startBound: Int, widthInChunks: Int): Int {
            return startBound + widthInChunks - 1
        }

        private fun getBottomChunk(centerChunkY: Int, heighInChunks: Int): Int {
            return centerChunkY - (heighInChunks / 2)
        }
    }

    private var _simulationId: Short = simulationId
    private var _centerChunkX: Int = centerChunkX
    private var _centerChunkY: Int = centerChunkY
    private var _startChunk: Int = startChunk
    private var _topChunk: Int = topChunk
    private var _endChunk: Int = endChunk
    private var _bottomChunk: Int = bottomChunk

    public override val simulationId: Short
        get() = _simulationId
    public override val centerChunkX: Int
        get() = _centerChunkX
    public override val centerChunkY: Int
        get() = _centerChunkY
    public override val startChunk: Int
        get() = _startChunk
    public override val topChunk: Int
        get() = _topChunk
    public override val endChunk: Int
        get() = _endChunk
    public override val bottomChunk: Int
        get() = _bottomChunk

    public fun update(
        simulationId: Short,
        centerWorldX: Int, centerWorldY: Int,
        widthInChunks: Int, heightInChunks: Int
    ) {
        val centerChunkX: Int = centerWorldX shr Constants.CHUNK_SIZE_LOG_2
        val centerChunkY: Int = centerWorldY shr Constants.CHUNK_SIZE_LOG_2

        val startBound = getStartChunk(centerChunkX, widthInChunks)
        val bottomBound = getBottomChunk(centerChunkY, heightInChunks)
        val endBound = getEndChunk(startBound, widthInChunks)
        val topBound = getTopChunk(bottomBound, heightInChunks)

        replace(
            simulationId,
            centerChunkX, centerChunkY,
            startBound, topBound, endBound, bottomBound
        )
    }

    public fun update(bounds: MutableSimulationBounds) {
        replace(
            bounds.simulationId,
            bounds.centerChunkX, bounds.centerChunkY,
            bounds.startChunk, bounds.topChunk, bounds.endChunk, bounds.bottomChunk
        )
    }

    public fun replace(
        simulationId: Short,
        centerChunkX: Int, centerChunkY: Int,
        startChunk: Int, topChunk: Int, endChunk: Int, bottomChunk: Int,
    ) {
        this._simulationId = simulationId
        this._centerChunkX = centerChunkX
        this._centerChunkY = centerChunkY
        this._startChunk = startChunk
        this._topChunk = topChunk
        this._endChunk = endChunk
        this._bottomChunk = bottomChunk
    }

    public fun asImmutable(): SimulationBounds {
        return of(
            this._simulationId,
            this._centerChunkX, this._centerChunkY,
            this._startChunk, this._topChunk, this._endChunk, this._bottomChunk
        )
    }

}