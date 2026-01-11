package com.calmperson.impl.serializer

import com.calmperson.api.core.scene.SimulationBounds
import com.calmperson.api.serializer.Serializer
import java.nio.ByteBuffer
import java.nio.ByteOrder

public class SimulationBoundsSerializer : Serializer<SimulationBounds> {

    private companion object {
        private const val BUFFER_SIZE = 16 + 4 + 4 + 4 + 4
    }

    override fun serialize(obj: SimulationBounds): ByteBuffer {
        val buffer = ByteBuffer.allocate(BUFFER_SIZE).order(ByteOrder.nativeOrder())
        buffer.put(obj.simulationId.toString().toByteArray())
        buffer.putInt(obj.left)
        buffer.putInt(obj.top)
        buffer.putInt(obj.right)
        buffer.putInt(obj.bottom)
        buffer.flip()
        return buffer
    }
}