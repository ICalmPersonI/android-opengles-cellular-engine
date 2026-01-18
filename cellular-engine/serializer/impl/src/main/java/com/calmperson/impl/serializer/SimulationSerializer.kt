package com.calmperson.impl.serializer

import com.calmperson.api.serializer.Serializer
import com.calmperson.simulation.api.simulation.Simulation
import java.nio.ByteBuffer

public class SimulationSerializer : Serializer<Simulation> {
    override fun serialize(obj: Simulation): ByteBuffer {
        return ByteBuffer.allocate(0)
    }
}