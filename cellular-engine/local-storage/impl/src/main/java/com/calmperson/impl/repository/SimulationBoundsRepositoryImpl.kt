package com.calmperson.impl.repository

import com.calmperson.api.Repository
import com.calmperson.api.scene.SimulationBounds
import com.calmperson.data_pesiter.DataPersister
import com.calmperson.deserializer.Deserializer
import com.calmperson.serializer.Serializer
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

public class SimulationBoundsRepositoryImpl(
    private val serializer: Serializer<SimulationBounds>,
    private val deserializer: Deserializer<SimulationBounds>,
    private val dataPersister: DataPersister
) : Repository<SimulationBounds> {

    private val map = ConcurrentHashMap<UUID, SimulationBounds>()

    override fun put(obj: SimulationBounds) {
        map.put(obj.simulationId, obj)
    }

    override fun get(id: UUID): SimulationBounds? {
        return map.get(id)
    }

    override fun remove(id: UUID): SimulationBounds? {
        return map.remove(id)
    }

    override fun contains(id: UUID): Boolean {
        return map.containsKey(id)
    }

    override fun getAll(): List<SimulationBounds> {
        return map.values.toList()
    }

    override suspend fun save() {
        TODO("Not yet implemented")
    }

    override suspend fun load() {
        TODO("Not yet implemented")
    }
}