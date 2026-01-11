package com.calmperson.impl.serializer

import com.calmperson.api.core.simulation.Simulation
import com.calmperson.api.serializer.Serializer
import java.nio.ByteBuffer

public class SimulationSerializer : Serializer<Simulation> {
    override fun serialize(obj: Simulation): ByteBuffer {
        return ByteBuffer.allocate(0)
    }
}