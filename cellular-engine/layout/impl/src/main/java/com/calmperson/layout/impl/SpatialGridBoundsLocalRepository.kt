package com.calmperson.layout.impl

import com.calmperson.local_storage.api.file.FileReader
import com.calmperson.local_storage.api.file.FileWriter
import com.calmperson.local_storage.api.repository.LocalRepository
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.tinylog.kotlin.Logger
import java.io.File
import kotlin.collections.toString

internal class SpatialGridBoundsLocalRepository(
    override val version: Int,
    fileReader: FileReader,
    fileWriter: FileWriter
) : LocalRepository<MutableSpatialGridBounds>(fileWriter, fileReader) {

    companion object {
        private const val DIR = "bounds"
    }

    @Serializable
    private data class Data(
        val version: Int,
        val bounds: MutableSpatialGridBounds
    )

    override fun put(obj: MutableSpatialGridBounds) {
        storage[obj.id] = obj
    }

    override fun get(id: Long): MutableSpatialGridBounds? {
        return storage.get(id)
    }

    override fun remove(id: Long): MutableSpatialGridBounds? {
        return storage.remove(id)
    }

    override fun contains(id: Long): Boolean {
        return storage.containsKey(id)
    }

    override fun getAll(): List<MutableSpatialGridBounds> {
        return storage.values.toList()
    }

    override suspend fun save(id: Long, dir: File): Boolean {
        val bounds = storage[id] ?: return false

        if (bounds.saveData(dir)) return false

        rename(dir, dataPath(id, "temp"), dataPath(id, "bin"))

        return true
    }

    override suspend fun load(id: Long, dir: File): Boolean {
        val data = loadData(id, dir) ?: return false

        storage[data.bounds.id] = data.bounds
        return true
    }

    private suspend fun loadData(id: Long, dir: File): Data? = try {
        val fileName = dataPath(id, "bin")
        read(
            dir = dir,
            fileName = fileName,
            message = "Failed to load spatial grid bounds"
        )?.let { bytes ->  Json.decodeFromString<Data>(bytes.toString(Charsets.UTF_8)) }
    } catch (e: SerializationException) {
        Logger.warn { "Failed to decode meta data" + "\n" + e.stackTraceToString() }
        null
    }

    private suspend fun MutableSpatialGridBounds.saveData(dir: File) = try {
        val fileName = dataPath(id, "temp")
        val data = Data(version, this)
        val json = Json.encodeToString(data)
        val byteArray = json.toByteArray()

        write(
            dir = dir,
            fileName = fileName,
            byteArray = byteArray,
            message = "Failed to save spatial grid bounds"
        )
    } catch (e: SerializationException) {
        Logger.warn { "Failed to encode meta data" + "\n" + e.stackTraceToString() }
        false
    }

    private fun dataPath(id: Long, ext: String) = "$DIR${File.separator}bounds$id.$ext"

}