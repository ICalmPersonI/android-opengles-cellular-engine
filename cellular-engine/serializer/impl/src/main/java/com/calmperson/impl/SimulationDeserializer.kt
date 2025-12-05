package com.calmperson.impl

import com.calmperson.api.simulation.Simulation
import com.calmperson.serializer.Deserializer
import java.nio.ByteBuffer

public class SimulationDeserializer : Deserializer<Simulation> {

    override fun deserialize(buffer: ByteBuffer): Simulation? {
        return null
    }

}