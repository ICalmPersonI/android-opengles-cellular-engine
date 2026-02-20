package com.calmperson.layout.impl.simulation_bounds

import com.calmperson.local_storage.api.file.FileReader
import com.calmperson.local_storage.api.file.FileWriter
import com.calmperson.local_storage.api.repository.LocalRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import java.io.File

internal class SimulationBoundsLocalRepository(
    private val fileReader: FileReader,
    private val fileWriter: FileWriter
) : LocalRepository<MutableSimulationBounds> {

    private val map = HashMap<Long, MutableSimulationBounds>()

    private val mutex = Mutex()

    override suspend fun put(obj: MutableSimulationBounds): Unit = mutex.withLock {
        map[obj.id] = obj
    }

    override suspend fun get(id: Long): MutableSimulationBounds? = mutex.withLock {
        return map.get(id)
    }

    override suspend fun remove(id: Long): MutableSimulationBounds? = mutex.withLock {
        return map.remove(id)
    }

    override suspend fun contains(id: Long): Boolean = mutex.withLock {
        return map.containsKey(id)
    }

    override suspend fun getAll(): List<MutableSimulationBounds> = mutex.withLock {
        return map.values.toList()
    }

    override suspend fun save(dir: File) = mutex.withLock {
        for (bounds in map.values) {
            val json = Json.encodeToString(bounds)
            val file = File(dir, bounds.id.toString())
            fileWriter.write(json.toByteArray(), file)
        }
    }

    override suspend fun load(dir: Array<File>) = mutex.withLock {
        for (file in dir) {
            fileReader.read(file)?.let { byteArray ->
                val bounds = Json.decodeFromString<MutableSimulationBounds>(byteArray.toString(Charsets.UTF_8))
                map[bounds.id] = bounds
            }
        }
    }
}