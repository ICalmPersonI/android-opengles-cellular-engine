package com.calmperson.layout.impl.simulation_bounds

import com.calmperson.local_storage.api.file.FileReader
import com.calmperson.local_storage.api.file.FileWriter
import com.calmperson.local_storage.api.repository.LocalRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.tinylog.kotlin.Logger
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlin.collections.toString

internal class SimulationBoundsLocalRepository(
    override val version: Int,
    private val fileReader: FileReader,
    private val fileWriter: FileWriter
) : LocalRepository<MutableSimulationBounds> {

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

    override suspend fun save(id: Long, dir: File): Result<Unit> = mutex.withLock {
        val bounds = map[id] ?: return Result.failure(IllegalArgumentException())

        val fileName = "$DIR${File.separator}bounds$id.temp"
        val data = Data(version, bounds)
        val json = Json.encodeToString(data)
        val byteArray = json.toByteArray()

        write(
            dir = dir,
            fileName = fileName,
            byteArray = byteArray,
            message = "Failed to save SimulationBounds"
        ).let { result -> if (result.isFailure) return@withLock result }

        commit(dir, "$DIR${File.separator}bounds$id")

        return@withLock Result.success(Unit)
    }

    override suspend fun load(id: Long, dir: File): Result<Unit> = mutex.withLock {
        val fileName = "$DIR${File.separator}bounds$id.bin"
        val data = read(
            dir = dir,
            fileName = fileName,
            message = "Failed to load meta simulation bounds data"
        ).onFailure { return@withLock Result.failure(it) }.getOrNull()!!

        map[data.bounds.id] = data.bounds
        return@withLock Result.success(Unit)
    }

    private fun commit(dir: File, path: String) {
        val source = File(dir, "$path.temp").toPath()
        val target = File(dir, "$path.bin").toPath()

        Files.createDirectories(target.parent)
        Files.move(
            source,
            target,
            StandardCopyOption.ATOMIC_MOVE,
            StandardCopyOption.REPLACE_EXISTING
        )
    }

    private suspend fun read(dir: File, fileName: String, message: String): Result<Data> = try {
        val bytes = withContext(Dispatchers.IO) {
            val file = File(dir, fileName)
            fileReader.read(file)
        }
        if (bytes == null) {
            Result.failure(NullPointerException())
        } else {
            Result.success(Json.decodeFromString<Data>(bytes.toString(Charsets.UTF_8)))
        }
    } catch (e: Exception) {
        Logger.warn { message + "\n" + e.stackTraceToString() }
        Result.failure(e)
    }

    private suspend fun write(dir: File, fileName: String, byteArray: ByteArray, message: String): Result<Unit> = try {
        withContext(Dispatchers.IO) {
            val file = File(dir, fileName)
            file.parentFile?.mkdirs()
            fileWriter.write(byteArray, file)
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Logger.warn { message + "\n" + e.stackTraceToString() }
        Result.failure(e)
    }

}