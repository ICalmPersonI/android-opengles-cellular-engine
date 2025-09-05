package com.calmperson.cellularengine.domain.simulation.bounds

public abstract class SimulationBounds(
    public open val simulationId: Short,
    public open val centerChunkX: Int, public open val centerChunkY: Int,
    public open val startChunk: Int, public open val topChunk: Int, public open val endChunk: Int, public open val bottomChunk: Int,
) {

    public companion object {
        public fun of(
            simulationId: Short,
            centerChunkX: Int, centerChunkY: Int,
            startChunk: Int, topChunk: Int, endChunk: Int, bottomChunk: Int,
        ): SimulationBounds {
            return object : SimulationBounds(
                simulationId,
                centerChunkX, centerChunkY,
                startChunk, topChunk, endChunk, bottomChunk
            ) { }
        }
    }

    public fun copy(): SimulationBounds {
        return of(
            simulationId,
            centerChunkX, centerChunkY,
            startChunk, topChunk, endChunk, bottomChunk
        )
    }


    override fun toString(): String {
        return "SimulationBounds(" +
                "_simulationId=$simulationId," +
                " _centerChunkX=$centerChunkX, _centerChunkY=$centerChunkY," +
                " _startChunk=$startChunk, _topChunk=$topChunk, _endChunk=$endChunk, _bottomChunk=$bottomChunk" +
                ")"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as SimulationBounds

        if (simulationId != other.simulationId) return false
        if (centerChunkX != other.centerChunkX) return false
        if (centerChunkY != other.centerChunkY) return false
        if (startChunk != other.startChunk) return false
        if (topChunk != other.topChunk) return false
        if (endChunk != other.endChunk) return false
        if (bottomChunk != other.bottomChunk) return false

        return true
    }

    override fun hashCode(): Int {
        var result = simulationId.toInt()
        result = 31 * result + centerChunkX
        result = 31 * result + centerChunkY
        result = 31 * result + startChunk
        result = 31 * result + topChunk
        result = 31 * result + endChunk
        result = 31 * result + bottomChunk
        return result
    }
}