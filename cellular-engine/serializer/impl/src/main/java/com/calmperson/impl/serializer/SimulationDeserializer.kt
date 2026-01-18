package com.calmperson.impl.serializer

import com.calmperson.api.serializer.Deserializer
import com.calmperson.simulation.api.simulation.Simulation
import java.nio.ByteBuffer

public class SimulationDeserializer : Deserializer<Simulation> {

    override fun deserialize(buffer: ByteBuffer): Simulation? {
        return null
    }

}