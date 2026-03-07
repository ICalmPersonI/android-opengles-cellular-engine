package com.calmperson.spatial_grid.impl.repository

import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.local_storage.api.repository.LocalRepository
import com.calmperson.spatial_grid.impl.instance.SpatialGridInstanceImpl
import com.calmperson.local_storage.api.file.FileWriter
import com.calmperson.local_storage.api.file.FileReader
import com.calmperson.spatial_grid.api.tile.TileSize
import com.calmperson.spatial_grid.impl.processor.task.ApplyUint8BufferTask
import com.calmperson.spatial_grid.impl.processor.task.RequestUint8BufferTask
import com.calmperson.uint8_buffer.api.Uint8Buffer
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.File
import org.tinylog.kotlin.Logger
import java.util.UUID

internal class SpatialGridInstanceLocalRepository(
    override val version: Int,
    private val offRenderProcessor: OffRenderProcessor,
    private val glObjectAllocator: GlObjectAllocator,
    fileWriter: FileWriter,
    fileReader: FileReader
) : LocalRepository<SpatialGridInstanceImpl>(fileWriter, fileReader) {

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
        private val CELL_STATE_COLOR_TABLE_DIR = "${MAIN_DIR}${File.separator}cell_color_table"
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

    override suspend fun save(id: Long, dir: File): Boolean = mutex.withLock {
        val instance = map[id] ?: return false

        if (instance.saveMetaData(dir)) return false
        if (instance.saveCellStateColorTableContent(dir)) return false

        if (requestUint8Buffer(instance) { buffer ->
            withContext(Dispatchers.IO) {
                saveSpatialGridContent(id, buffer, dir)
            }
        }.await()) return false

        commit(id, dir)

        return@withLock true
    }

    override suspend fun load(id: Long, dir: File): Boolean = mutex.withLock {
        val metaData = loadMetaData(id, dir) ?: return false
        if (metaData.version != version) {
            Logger.warn { "The file version does not equal current repository version." }
            return false
        }

        val content = loadSpatialGridContent(id, dir) ?: return false
        val cellColorRegistryContent = loadCellStateColorTableContent(id, dir) ?: return false

        val (_, width, height) = metaData
        val tileSize = TileSize(metaData.tileSize)

        val instance = SpatialGridInstanceImpl.create(
            id = id,
            width = width,
            height = height,
            tileSize = tileSize,
            glObjectAllocator = glObjectAllocator,
            cellStateColorTableContent = cellColorRegistryContent
        )

        applyUint8Buffer(instance, content)

        map[instance.id] = instance

        return@withLock true
    }

    private fun commit(id: Long, dir: File) {
        rename(dir, metaDataPath(id, "temp"), metaDataPath(id, "bin"))
        rename(dir,cellStateColorTablePath(id, "temp"), cellStateColorTablePath(id, "bin"))
        rename(dir,spatialGridContentPath(id, "temp"), spatialGridContentPath(id, "bin"))
    }

    private suspend fun SpatialGridInstanceImpl.saveMetaData(dir: File): Boolean = try {
        val spatialGrid = this.tripleBuffer.back
        val metaData = MetaData(
            version = version,
            width = spatialGrid.width,
            height = spatialGrid.height,
            tileSize = spatialGrid.tileSize.size
        )
        write(
            dir = dir,
            fileName = metaDataPath(id, "temp"),
            byteArray = Json.encodeToString(metaData).toByteArray(),
            message = "Failed to save meta data"
        )
    } catch (e: SerializationException) {
        Logger.warn { "Failed to encode meta data" + "\n" + e.stackTraceToString() }
        false
    }

    private suspend fun loadMetaData(id: Long, dir: File): MetaData? = try {
        read(
            dir = dir,
            fileName = metaDataPath(id, "bin"),
            message = "Failed to load meta data"
        )?.let { bytes -> Json.decodeFromString<MetaData>(bytes.toString(Charsets.UTF_8)) }
    } catch (e: SerializationException) {
        Logger.warn { "Failed to decode meta data" + "\n" + e.stackTraceToString() }
        null
    }

    private suspend fun saveSpatialGridContent(id: Long, buffer: Uint8Buffer, dir: File): Boolean = writeUint8Buffer(
        dir = dir,
        fileName = spatialGridContentPath(id, "temp"),
        buffer = buffer,
        message = "Failed to save SpatialGridContent"
    )

    private suspend fun loadSpatialGridContent(id: Long, dir: File): Uint8Buffer? = readAsUint8Buffer(
        dir = dir,
        fileName = spatialGridContentPath(id, "bin"),
        message = "Failed to load SpatialGridContent"
    )

    private suspend fun SpatialGridInstanceImpl.saveCellStateColorTableContent(dir: File): Boolean = write(
        dir = dir,
        fileName = cellStateColorTablePath(id, "temp"),
        byteArray = this.cellStateColorTable.serialize(),
        message = "Failed to save cellStateColorTableContent"
    )

    private suspend fun loadCellStateColorTableContent(id: Long, dir: File): ByteArray? = read(
        dir = dir,
        fileName = cellStateColorTablePath(id, "bin"),
        message = "Failed to load cellStateColorTableContent"
    )

    private fun metaDataPath(id: Long, ext: String) = "${META_DATA_DIR}${File.separator}meta_data${id}.$ext"
    private fun spatialGridContentPath(id: Long, ext: String) = "${SPATIAL_GRID_CONTENT_DIR}${File.separator}content${id}.$ext"
    private fun cellStateColorTablePath(id: Long, ext: String) = "${CELL_STATE_COLOR_TABLE_DIR}${File.separator}content${id}.$ext"


    private suspend fun applyUint8Buffer(instance: SpatialGridInstanceImpl, buffer: Uint8Buffer) {
        val task = ApplyUint8BufferTask(
            id = UUID.randomUUID(),
            spatialGridTripleBuffer = instance.tripleBuffer,
            spatialGridWriteBuffer = instance.writeBuffer,
            buffer = buffer
        )

        val queueId = instance.id
        offRenderProcessor.pushTask(queueId, task)
    }

    private suspend fun <T> requestUint8Buffer(
        instance: SpatialGridInstanceImpl, result: suspend (Uint8Buffer) -> T
    ): CompletableDeferred<T> {
        val done = CompletableDeferred<T>()
        val task = RequestUint8BufferTask(
            id = UUID.randomUUID(),
            spatialGridTripleBuffer = instance.tripleBuffer,
            spatialGridReadBuffer = instance.readBuffer,
            result = { buffer ->
                done.complete(result.invoke(buffer))
            }
        )

        val queueId = instance.id
        offRenderProcessor.pushTask(queueId, task)

        return done
    }

}