package com.calmperson.spatial_grid.impl.repository

import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.local_storage.api.repository.LocalRepository
import com.calmperson.spatial_grid.impl.instance.SpatialGridInstanceImpl
import com.calmperson.spatial_grid.impl.processor.SpatialGridProcessor
import com.calmperson.local_storage.api.file.FileWriter
import com.calmperson.local_storage.api.file.FileReader
import com.calmperson.spatial_grid.api.tile.TileSize
import com.calmperson.uint8_buffer.api.Uint8Buffer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import org.tinylog.kotlin.Logger
import java.nio.file.Files
import java.nio.file.StandardCopyOption

internal class SpatialGridInstanceLocalRepository(
    override val version: Int,
    private val spatialGridProcessor: SpatialGridProcessor,
    private val glObjectAllocator: GlObjectAllocator,
    private val fileWriter: FileWriter,
    private val fileReader: FileReader
) : LocalRepository<SpatialGridInstanceImpl> {

    @Serializable
    private data class MetaData(
        val version: Int,
        val width: Int,
        val height: Int,
        val tileSize: Int,
    )

    companion object {
        private const val MAIN_DIR = "spatial_grid_instance"
        private val META_DATA_DIR = "${MAIN_DIR}${File.separator}spatial_grid_meta_data"
        private val SPATIAL_GRID_CONTENT_DIR = "${MAIN_DIR}${File.separator}spatial_grid_content"
        private val CELL_COLOR_REGISTRY_DIR = "${MAIN_DIR}${File.separator}cell_color_registry"
    }

    private val map = HashMap<Long, SpatialGridInstanceImpl>()

    private val mutex = Mutex()

    override suspend fun put(obj: SpatialGridInstanceImpl) = mutex.withLock {
        map[obj.id] = obj
    }

    override suspend fun get(id: Long): SpatialGridInstanceImpl? = mutex.withLock {
        return map[id]
    }

    override suspend fun remove(id: Long): SpatialGridInstanceImpl? = mutex.withLock {
        return remove(id)
    }

    override suspend fun contains(id: Long): Boolean = mutex.withLock {
        return map.contains(id)
    }

    override suspend fun getAll(): List<SpatialGridInstanceImpl> = mutex.withLock {
        return map.values.toList()
    }

    override suspend fun save(id: Long, dir: File): Result<Unit> = mutex.withLock {
        val instance = map[id] ?: return Result.failure(IllegalArgumentException())

        instance.saveMetaData(dir).let { result -> if (result.isFailure) return@withLock result }
        instance.saveCellColorRegistryContent(dir).let { result -> if (result.isFailure) return@withLock result }

        spatialGridProcessor.requestUint8Buffer(instance) { buffer ->
            withContext(Dispatchers.IO) {
                saveSpatialGridContent(id, buffer, dir)
            }
        }.await().let { result -> if (result.isFailure) return@withLock result }

        commit(id, dir)

        return@withLock Result.success(Unit)
    }

    override suspend fun load(id: Long, dir: File): Result<Unit> = mutex.withLock {
        val metaData = loadMetaData(id, dir).onFailure { return@withLock Result.failure(it) }.getOrNull()
        if (metaData!!.version != version) return@withLock Result.failure(IllegalStateException("The file version does not equal current repository version."))

        val content = loadSpatialGridContent(id, dir).onFailure { return@withLock Result.failure(it) }.getOrNull()
        val cellColorRegistryContent = loadCellColorRegistryContent(id, dir).onFailure { return@withLock Result.failure(it) }.getOrNull()

        val (_, width, height) = metaData
        val tileSize = TileSize(metaData.tileSize)

        val instance = SpatialGridInstanceImpl.create(
            id = id,
            width = width,
            height = height,
            tileSize = tileSize,
            glObjectAllocator = glObjectAllocator,
            cellColorRegistryContent = cellColorRegistryContent
        )

        spatialGridProcessor.applyUint8Buffer(instance, content!!)

        map[instance.id] = instance

        return@withLock Result.success(Unit)
    }

    private fun commit(id: Long, dir: File) {
        fun rename(path: String) {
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

        rename("${META_DATA_DIR}${File.separator}meta_data$id")
        rename("${CELL_COLOR_REGISTRY_DIR}${File.separator}content$id")
        rename("${SPATIAL_GRID_CONTENT_DIR}${File.separator}content$id")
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

    private suspend fun writeUint8Buffer(dir: File, fileName: String, buffer: Uint8Buffer, message: String): Result<Unit> = try {
        withContext(Dispatchers.IO) {
            val file = File(dir, fileName)
            file.parentFile?.mkdirs()
            fileWriter.write(buffer, file)
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Logger.warn { message + "\n" + e.stackTraceToString() }
        Result.failure(e)
    }

    private suspend inline fun <reified T> read(dir: File, fileName: String, message: String): Result<T> = try {
        val bytes = withContext(Dispatchers.IO) {
            val file = File(dir, fileName)
            fileReader.read(file)
        }
        if (bytes == null) {
            Result.failure(NullPointerException())
        } else {
            Result.success(Json.decodeFromString<T>(bytes.toString(Charsets.UTF_8)))
        }
    } catch (e: Exception) {
        Logger.warn { message + "\n" + e.stackTraceToString() }
        Result.failure(e)
    }

    private suspend fun readAsUint8Buffer(dir: File, fileName: String, message: String): Result<Uint8Buffer> = try {
        val buffer = withContext(Dispatchers.IO) {
            val file = File(dir, fileName)
            fileReader.readAsUint8Buffer(file)
        }
        if (buffer == null) {
            Result.failure(NullPointerException())
        } else {
            Result.success(buffer)
        }
    } catch (e: Exception) {
        Logger.warn { message + "\n" + e.stackTraceToString() }
        Result.failure(e)
    }

    private suspend fun SpatialGridInstanceImpl.saveMetaData(dir: File): Result<Unit> {
        val spatialGrid = this.tripleBuffer.back
        val metaData = MetaData(
            version = version,
            width = spatialGrid.width,
            height = spatialGrid.height,
            tileSize = spatialGrid.tileSize.size
        )
        val byteArray = Json.encodeToString(metaData).toByteArray()
        val fileName = metaDataPath(id, "temp")
        return write(
            dir = dir,
            fileName = fileName,
            byteArray = byteArray,
            message = "Failed to save meta data"
        )
    }

    private suspend fun loadMetaData(id: Long, dir: File): Result<MetaData> {
        val fileName = metaDataPath(id, "bin")
        return read(
            dir = dir,
            fileName = fileName,
            message = "Failed to load meta data"
        )
    }

    private suspend fun saveSpatialGridContent(id: Long, buffer: Uint8Buffer, dir: File): Result<Unit> {
        val fileName = spatialGridContentPath(id, "temp")
        return writeUint8Buffer(
            dir = dir,
            fileName = fileName,
            buffer = buffer,
            message = "Failed to save SpatialGridContent"
        )
    }

    private suspend fun loadSpatialGridContent(id: Long, dir: File): Result<Uint8Buffer> {
        val fileName = spatialGridContentPath(id, "bin")
        return readAsUint8Buffer(
            dir = dir,
            fileName = fileName,
            message = "Failed to load SpatialGridContent"
        )
    }

    private suspend fun SpatialGridInstanceImpl.saveCellColorRegistryContent(dir: File): Result<Unit> {
        val fileName = cellColorRegistryContentPath(id, "temp")
        val byteArray = this.cellColorRegistry.serialize()
        return write(
            dir = dir,
            fileName = fileName,
            byteArray = byteArray,
            message = "Failed to save cellColorRegistryContent"
        )
    }

    private suspend fun loadCellColorRegistryContent(id: Long, dir: File): Result<ByteArray> {
        val fileName = cellColorRegistryContentPath(id, "bin")
        return read(
            dir = dir,
            fileName = fileName,
            message = "Failed to load cellColorRegistryContent"
        )
    }

    private fun metaDataPath(id: Long, ext: String) = "${META_DATA_DIR}${File.separator}meta_data${id}.$ext"
    private fun spatialGridContentPath(id: Long, ext: String) = "${SPATIAL_GRID_CONTENT_DIR}${File.separator}content${id}.$ext"
    private fun cellColorRegistryContentPath(id: Long, ext: String) = "${CELL_COLOR_REGISTRY_DIR}${File.separator}content${id}.$ext"

}