package com.calmperson.impl.serializer

import com.calmperson.api.core.simulation.Simulation
import com.calmperson.api.serializer.Deserializer
import java.nio.ByteBuffer

public class SimulationDeserializer : Deserializer<Simulation> {

    override fun deserialize(buffer: ByteBuffer): Simulation? {
        return null
    }

}