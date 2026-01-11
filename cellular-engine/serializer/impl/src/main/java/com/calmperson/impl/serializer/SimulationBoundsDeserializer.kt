package com.calmperson.impl.serializer

import com.calmperson.api.core.scene.SimulationBounds
import com.calmperson.impl.core.scene.simulation.bounds.MutableSimulationBounds
import com.calmperson.api.serializer.Deserializer
import java.nio.ByteBuffer
import java.util.UUID

public class SimulationBoundsDeserializer : Deserializer<SimulationBounds> {

    override fun deserialize(buffer: ByteBuffer): SimulationBounds {
        val id: UUID = buffer.getUUID()
        val left = buffer.int
        val top = buffer.int
        val right = buffer.int
        val bottom = buffer.int
        return MutableSimulationBounds(id, left, top, right, bottom)
    }

    private fun ByteBuffer.getUUID(): UUID {
        val mostSigBits = this.long
        val leastSigBits = this.long
        return UUID(mostSigBits, leastSigBits)
    }
}