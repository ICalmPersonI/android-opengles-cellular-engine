package com.calmperson.layout.impl.simulation_bounds

import com.calmperson.api.local_storage.Repository
import com.calmperson.api.serializer.Deserializer
import com.calmperson.api.serializer.Serializer
import com.calmperson.impl.local_storage.data_persister.DataPersister
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap

internal class SimulationBoundsRepository : Repository<MutableSimulationBounds> {

    private companion object {
        private const val BUFFER_SIZE = 16 + 4 + 4 + 4 + 4
    }

    private val serializer = Serializer<MutableSimulationBounds> { obj ->
        val buffer = ByteBuffer.allocate(BUFFER_SIZE).order(ByteOrder.nativeOrder())
        buffer.put(obj.id.toString().toByteArray())
        buffer.putInt(obj.minX)
        buffer.putInt(obj.minY)
        buffer.putInt(obj.maxX)
        buffer.putInt(obj.maxY)
        buffer.flip()
        buffer
    }

    private val deserializer = Deserializer { buffer ->

        val id: Long = buffer.getLong()
        val minX = buffer.int
        val minY = buffer.int
        val maxX = buffer.int
        val maxY = buffer.int
        MutableSimulationBounds(id, minX, minY, maxX, maxY)
    }

    private val map = ConcurrentHashMap<Long, MutableSimulationBounds>()

    override fun put(obj: MutableSimulationBounds) {
        map.put(obj.id, obj)
    }

    override fun get(id: Long): MutableSimulationBounds? {
        return map.get(id)
    }

    override fun remove(id: Long): MutableSimulationBounds? {
        return map.remove(id)
    }

    override fun contains(id: Long): Boolean {
        return map.containsKey(id)
    }

    override fun getAll(): List<MutableSimulationBounds> {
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
            map.put(bounds.id, bounds)
        }
    }
}