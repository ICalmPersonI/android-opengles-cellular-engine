package com.calmperson.impl

import com.calmperson.api.simulation.Simulation
import com.calmperson.serializer.Serializer
import java.nio.ByteBuffer

public class SimulationSerializer : Serializer<Simulation> {
    override fun serialize(obj: Simulation): ByteBuffer {
        return ByteBuffer.allocate(0)
    }
}