package com.calmperson.layout.impl.simulation_bounds

import com.calmperson.api.local_storage.Repository
import com.calmperson.api.serializer.Deserializer
import com.calmperson.api.serializer.Serializer
import com.calmperson.impl.local_storage.data_persister.DataPersister
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

internal class SimulationBoundsRepository : Repository<MutableSimulationBounds> {

    private companion object {
        private const val BUFFER_SIZE = 16 + 4 + 4 + 4 + 4
    }

    private val serializer = Serializer<MutableSimulationBounds> { obj ->
        val buffer = ByteBuffer.allocate(BUFFER_SIZE).order(ByteOrder.nativeOrder())
        buffer.put(obj.simulationId.toString().toByteArray())
        buffer.putInt(obj.left)
        buffer.putInt(obj.top)
        buffer.putInt(obj.right)
        buffer.putInt(obj.bottom)
        buffer.flip()
        buffer
    }

    private val deserializer = Deserializer { buffer ->

        fun ByteBuffer.getUUID(): UUID {
            val mostSigBits = this.long
            val leastSigBits = this.long
            return UUID(mostSigBits, leastSigBits)
        }

        val id: UUID = buffer.getUUID()
        val left = buffer.int
        val top = buffer.int
        val right = buffer.int
        val bottom = buffer.int
        MutableSimulationBounds(id, left, top, right, bottom)
    }

    private val map = ConcurrentHashMap<UUID, MutableSimulationBounds>()

    override fun put(obj: MutableSimulationBounds) {
        map.put(obj.simulationId, obj)
    }

    override fun get(id: UUID): MutableSimulationBounds? {
        return map.get(id)
    }

    override fun remove(id: UUID): MutableSimulationBounds? {
        return map.remove(id)
    }

    override fun contains(id: UUID): Boolean {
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
            map.put(bounds.simulationId, bounds)
        }
    }
}