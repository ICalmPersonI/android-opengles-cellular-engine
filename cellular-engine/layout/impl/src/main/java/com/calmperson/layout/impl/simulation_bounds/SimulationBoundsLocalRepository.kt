package com.calmperson.layout.impl.simulation_bounds

import com.calmperson.local_storage.api.file.FileReader
import com.calmperson.local_storage.api.file.FileWriter
import com.calmperson.local_storage.api.repository.LocalRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.tinylog.kotlin.Logger
import java.io.File
import kotlin.collections.toString

internal class SimulationBoundsLocalRepository(
    override val version: Int,
    fileReader: FileReader,
    fileWriter: FileWriter
) : LocalRepository<MutableSimulationBounds>(fileWriter, fileReader) {

    companion object {
        private const val DIR = "bounds"
    }

    @Serializable
    private data class Data(
        val version: Int,
        val bounds: MutableSimulationBounds
    )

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

    override suspend fun save(id: Long, dir: File): Boolean = mutex.withLock {
        val bounds = map[id] ?: return false

        if (bounds.saveData(dir)) return false

        rename(dir, dataPath(id, "temp"), dataPath(id, "bin"))

        return@withLock true
    }

    override suspend fun load(id: Long, dir: File): Boolean = mutex.withLock {
        val data = loadData(id, dir) ?: return false

        map[data.bounds.id] = data.bounds
        return@withLock true
    }

    private suspend fun loadData(id: Long, dir: File): Data? = try {
        val fileName = dataPath(id, "bin")
        read(
            dir = dir,
            fileName = fileName,
            message = "Failed to load simulation bounds"
        )?.let { bytes ->  Json.decodeFromString<Data>(bytes.toString(Charsets.UTF_8)) }
    } catch (e: SerializationException) {
        Logger.warn { "Failed to decode meta data" + "\n" + e.stackTraceToString() }
        null
    }

    private suspend fun MutableSimulationBounds.saveData(dir: File) = try {
        val fileName = dataPath(id, "temp")
        val data = Data(version, this)
        val json = Json.encodeToString(data)
        val byteArray = json.toByteArray()

        write(
            dir = dir,
            fileName = fileName,
            byteArray = byteArray,
            message = "Failed to save SimulationBounds"
        )
    } catch (e: SerializationException) {
        Logger.warn { "Failed to encode meta data" + "\n" + e.stackTraceToString() }
        false
    }

    private fun dataPath(id: Long, ext: String) = "$DIR${File.separator}bounds$id.$ext"

}