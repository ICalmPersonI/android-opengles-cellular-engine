package com.calmperson.simulation.impl.simulation

import com.calmperson.api.local_storage.Repository
import com.calmperson.api.serializer.Deserializer
import com.calmperson.api.serializer.Serializer
import com.calmperson.impl.local_storage.data_persister.DataPersister
import java.io.File
import java.nio.ByteBuffer
import java.util.concurrent.ConcurrentHashMap

internal class SimulationRepository : Repository<SimulationImpl> {

    private val serializer = Serializer<SimulationImpl> { ByteBuffer.allocate(0) }
    private val deserializer = Deserializer<SimulationImpl> { null }

    private val map = ConcurrentHashMap<Long, SimulationImpl>()

    override fun put(obj: SimulationImpl) {
        map.put(obj.id, obj)
    }

    override fun get(id: Long): SimulationImpl? {
        return map.get(id)
    }

    override fun remove(id: Long): SimulationImpl? {
        return map.remove(id)
    }

    override fun contains(id: Long): Boolean {
        return map.containsKey(id)
    }

    override fun getAll(): List<SimulationImpl> {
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
            deserializer.deserialize(buffer)?.let { simulation ->
                map.put(simulation.id, simulation)
            }
        }
    }
}