package com.calmperson.impl.repository

import com.calmperson.api.Repository
import com.calmperson.api.simulation.Simulation
import com.calmperson.data_pesiter.DataPersister
import com.calmperson.deserializer.Deserializer
import com.calmperson.serializer.Serializer
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

public class SimulationRepositoryImpl(
    private val serializer: Serializer<Simulation>,
    private val deserializer: Deserializer<Simulation>,
    private val dataPersister: DataPersister
) : Repository<Simulation> {

    private val map = ConcurrentHashMap<UUID, Simulation>()

    override fun put(obj: Simulation) {
        map.put(obj.id, obj)
    }

    override fun get(id: UUID): Simulation? {
        return map.get(id)
    }

    override fun remove(id: UUID): Simulation? {
        return map.remove(id)
    }

    override fun contains(id: UUID): Boolean {
        return map.containsKey(id)
    }

    override fun getAll(): List<Simulation> {
        return map.values.toList()
    }

    override suspend fun save() {
        TODO("Not yet implemented")
    }

    override suspend fun load() {
        TODO("Not yet implemented")
    }
}