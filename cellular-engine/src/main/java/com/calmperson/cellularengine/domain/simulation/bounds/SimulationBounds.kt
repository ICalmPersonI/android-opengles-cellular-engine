package com.calmperson.cellularengine.domain.simulation.bounds

import com.calmperson.cellularengine.Constants

public class SimulationBounds private constructor(
    simulationId: Short,
    centerChunkX: Int, centerChunkY: Int,
    startChunk: Int, topChunk: Int, endChunk: Int, bottomChunk: Int,
) {

    private var _simulationId: Short = simulationId
    private var _centerChunkX: Int = centerChunkX
    private var _centerChunkY: Int = centerChunkY
    private var _startChunk: Int = startChunk
    private var _topChunk: Int = topChunk
    private var _endChunk: Int = endChunk
    private var _bottomChunk: Int = bottomChunk

    public val simulationId: Short
        get() = _simulationId
    public val centerChunkX: Int
        get() = _centerChunkX
    public val centerChunkY: Int
        get() = _centerChunkY
    public val startChunk: Int
        get() = _startChunk
    public val topChunk: Int
        get() = _topChunk
    public val endChunk: Int
        get() = _endChunk
    public val bottomChunk: Int
        get() = _bottomChunk

    public companion object {

        public fun of(
            simulationId: Short = -1,
            centerWorldX: Int = 0, centerWorldY: Int = 0,
            widthInChunks: Int = 0, heightInChunks: Int = 0,
        ): SimulationBounds {
            val centerChunkX: Int = centerWorldX shr Constants.CHUNK_SIZE_LOG_2
            val centerChunkY: Int = centerWorldY shr Constants.CHUNK_SIZE_LOG_2

            val startBound = getStartChunk(centerChunkX, widthInChunks)
            val bottomBound = getBottomChunk(centerChunkY, heightInChunks)
            val endBound = getEndChunk(startBound, widthInChunks)
            val topBound = getTopChunk(bottomBound, heightInChunks)

            return SimulationBounds(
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

    public fun update(bounds: SimulationBounds) {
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

    public fun copy(): SimulationBounds {
        return of().also {
            it.replace(
                this._simulationId,
                this._centerChunkX, this._centerChunkY,
                this._startChunk, this._topChunk, this._endChunk, this._bottomChunk
            )
        }
    }

    override fun toString(): String {
        return "SimulationBounds(" +
                "_simulationId=$_simulationId," +
                " _centerChunkX=$_centerChunkX, _centerChunkY=$_centerChunkY," +
                " _startChunk=$_startChunk, _topChunk=$_topChunk, _endChunk=$_endChunk, _bottomChunk=$_bottomChunk" +
                ")"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as SimulationBounds

        if (_simulationId != other._simulationId) return false
        if (_centerChunkX != other._centerChunkX) return false
        if (_centerChunkY != other._centerChunkY) return false
        if (_startChunk != other._startChunk) return false
        if (_topChunk != other._topChunk) return false
        if (_endChunk != other._endChunk) return false
        if (_bottomChunk != other._bottomChunk) return false

        return true
    }

    override fun hashCode(): Int {
        var result = _simulationId.toInt()
        result = 31 * result + _centerChunkX
        result = 31 * result + _centerChunkY
        result = 31 * result + _startChunk
        result = 31 * result + _topChunk
        result = 31 * result + _endChunk
        result = 31 * result + _bottomChunk
        return result
    }

}