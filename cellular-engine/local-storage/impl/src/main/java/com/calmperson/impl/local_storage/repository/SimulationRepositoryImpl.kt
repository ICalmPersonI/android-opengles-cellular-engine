package com.calmperson.impl.local_storage.repository

import com.calmperson.api.local_storage.Repository
import com.calmperson.impl.local_storage.data_persister.DataPersister
import com.calmperson.api.serializer.Deserializer
import com.calmperson.api.serializer.Serializer
import com.calmperson.simulation.api.simulation.Simulation
import java.io.File
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

public class SimulationRepositoryImpl(
    private val serializer: Serializer<Simulation>,
    private val deserializer: Deserializer<Simulation>,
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

    override fun save(dir: File) {
        for (bounds in map.values) {
            val buffer = serializer.serialize(bounds)
            DataPersister.persist(dir, bounds.hashCode().toString(), buffer)
        }
    }

    override fun load(dir: Array<File>) {
        for (file in dir) {
            val buffer = DataPersister.retrieve(file)
            if (buffer.remaining() == 0) continue
            val simulation = deserializer.deserialize(buffer)
            map.put(simulation.id, simulation)
        }
    }
}