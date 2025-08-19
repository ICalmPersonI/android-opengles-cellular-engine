package com.calmperson.cellularengine.data.repository

import com.calmperson.cellularengine.domain.simulation.Simulation
import com.calmperson.cellularengine.domain.simulation.SimulationRepository
import it.unimi.dsi.fastutil.objects.ObjectCollection
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap

public class SimulationRepositoryImpl : SimulationRepository {

    private var id: Short = 0
    private val map = Short2ObjectOpenHashMap<Simulation>()

    override fun put(simulation: Simulation) {
        map.put(id++, simulation)
    }

    override fun get(id: Short): Simulation? {
        return map.get(id)
    }

    override fun getAll(): ObjectCollection<Simulation> {
        return map.values
    }

    override fun remove(id: Short): Simulation? {
        return map.remove(id)
    }

    override fun contains(id: Short): Boolean {
        return map.containsKey(id)
    }

    override fun getNextId(): Short {
        return id
    }
}