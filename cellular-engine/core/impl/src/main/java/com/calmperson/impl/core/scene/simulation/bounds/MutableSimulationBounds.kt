package com.calmperson.impl.core.scene.simulation.bounds

import com.calmperson.api.core.scene.SimulationBounds
import com.calmperson.impl.core.scene.Box
import java.util.UUID

public class MutableSimulationBounds : Box, SimulationBounds {

    override val simulationId: UUID
        get() = id

    public constructor(
        id: UUID,
        left: Int, top: Int, right: Int, bottom: Int
    ) : super(id, left, top, right, bottom)

    public companion object {

        public fun of(
            simulationId: UUID, x: Int, y: Int, width: Int, height: Int
        ): MutableSimulationBounds {

            val left = x - (width / 2)
            val bottom = y - (height / 2)
            val top = bottom + height - 1
            val right = left + width - 1

            return MutableSimulationBounds(
                simulationId,
                left, top, right, bottom
            )
        }

        public fun of(bounds: SimulationBounds): MutableSimulationBounds {
            return MutableSimulationBounds(bounds.simulationId, bounds.left, bounds.top, bounds.right, bounds.bottom)
        }
    }

    public fun moveTo(x: Int, y: Int, width: Int, height: Int) {

        val left = x - (width / 2)
        val bottom = y - (height / 2)
        val top = bottom + height - 1
        val right = left + width - 1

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