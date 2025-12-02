package com.calmperson.impl

import com.calmperson.api.simulation.Simulation
import com.calmperson.api.SimulationRepository
import java.util.concurrent.ConcurrentHashMap

public class SimulationRepositoryImpl : SimulationRepository {

    private var id: Short = 0
    private val map = ConcurrentHashMap<Short, Simulation>(Short.MAX_VALUE.toInt())

    override fun put(simulation: Simulation) {
        map.put(id++, simulation)
    }

    override fun get(id: Short): Simulation? {
        return map.get(id)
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

    override fun getAll(): List<Simulation> {
        return map.values.toList()
    }
}