package com.calmperson.impl.local_storage.repository

import com.calmperson.api.local_storage.Repository
import com.calmperson.api.core.scene.SimulationBounds
import com.calmperson.impl.local_storage.data_persister.DataPersister
import com.calmperson.api.serializer.Deserializer
import com.calmperson.api.serializer.Serializer
import java.io.File
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

public class SimulationBoundsRepositoryImpl(
    private val serializer: Serializer<SimulationBounds>,
    private val deserializer: Deserializer<SimulationBounds>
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
            val bounds = deserializer.deserialize(buffer)
            map.put(bounds.simulationId, bounds)
        }
    }
}