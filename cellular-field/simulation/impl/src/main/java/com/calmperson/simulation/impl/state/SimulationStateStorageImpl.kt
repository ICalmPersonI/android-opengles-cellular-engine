package com.calmperson.simulation.impl.state

import android.content.Context
import android.util.Log
import com.calmperson.simulation.api.state.SimulationStateStorage
import com.calmperson.simulation.api.state.SimulationStatisticsState
import com.calmperson.simulation.api.state.SpatialGridBoundsState
import com.calmperson.simulation.api.state.SpatialGridState
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.File
import java.nio.ByteBuffer

class SimulationStateStorageImpl(
    context: Context
) : SimulationStateStorage {

    companion object {
        private val TAG = SimulationStateStorage::class.simpleName!!

        private const val DIR_NAME = "simulation_state_storage"

        private const val SPATIAL_GRID_FIELD_STATE = "spatial_grid_state_%d.bin"
        private const val SPATIAL_GRID_CELL_STATE_COLOR_TABLE_STATE = "spatial_grid_cell_state_color_table_state_%d.bin"
        private const val SPATIAL_GRID_BOUNDS_STATE = "spatial_grid_bounds_state_%d.bin"
        private const val SIMULATION_STATISTICS_STATE = "simulation_statistics_state_%d.bin"

        private const val MAX_FILE_SIZE_MB = 256
        private const val MAX_FILE_SIZE_BYTES = MAX_FILE_SIZE_MB * 1024 * 1024
    }

    private val dir = File(context.cacheDir, DIR_NAME)

    override suspend fun putSpatialGridState(state: SpatialGridState) {
        val field = SPATIAL_GRID_FIELD_STATE.format(state.id)
        val table = SPATIAL_GRID_CELL_STATE_COLOR_TABLE_STATE.format(state.id)

        write(field, state.field, SpatialGridState::class.simpleName!!)
        write(table, state.cellStateColorTable.toByteArray(), SpatialGridState::class.simpleName!!)
    }

    override suspend fun putSpatialGridBoundsState(state: SpatialGridBoundsState) {
        if (state !is SpatialGridBoundsStateImpl) throw IllegalStateException()

        val key = SPATIAL_GRID_BOUNDS_STATE.format(state.id)
        val bytes = encode(state) ?: return

        write(key, bytes, SpatialGridBoundsState::class.simpleName!!)
    }

    override suspend fun putSimulationStatisticsState(state: SimulationStatisticsState) {
        if (state !is SimulationStatisticsStateImpl) throw IllegalStateException()

        val key = SIMULATION_STATISTICS_STATE.format(state.id)
        val bytes = encode(state) ?: return

        write(key, bytes, SimulationStatisticsState::class.simpleName!!)
    }

    override suspend fun getSpatialGridState(id: Long): SpatialGridState? {
        val field = SPATIAL_GRID_FIELD_STATE.format(id)
        val table = SPATIAL_GRID_CELL_STATE_COLOR_TABLE_STATE.format(id)

        val fieldContent = read(field, SpatialGridState::class.simpleName!!) ?: return null
        val tableContent = read(table, SpatialGridState::class.simpleName!!)?.toIntArray() ?: return null

        return SpatialGridStateImpl(
            id = id,
            field = fieldContent,
            cellStateColorTable = tableContent
        )
    }

    override suspend fun getSpatialGridBoundsState(id: Long): SpatialGridBoundsState? {
        val key = SPATIAL_GRID_BOUNDS_STATE.format(id)
        val bytes = read(key, SpatialGridBoundsState::class.simpleName!!) ?: return null

        val result = decode<SpatialGridBoundsStateImpl>(bytes)

        if (result == null) {
            deleteSpatialGridBoundsState(id)
        }

        return result
    }

    override suspend fun getSimulationStatisticsState(id: Long): SimulationStatisticsState? {
        val key = SIMULATION_STATISTICS_STATE.format(id)
        val bytes = read(key, SimulationStatisticsState::class.simpleName!!) ?: return null

        val result = decode<SimulationStatisticsStateImpl>(bytes)

        if (result == null) {
            deleteSimulationStatisticsState(id)
        }

        return result
    }

    override suspend fun deleteSpatialGridState(id: Long) {
        val field = SPATIAL_GRID_FIELD_STATE.format(id)
        val table = SPATIAL_GRID_CELL_STATE_COLOR_TABLE_STATE.format(id)

        file(field).takeIf(File::exists)?.delete()
        file(table).takeIf(File::exists)?.delete()
    }

    override suspend fun deleteSpatialGridBoundsState(id: Long) {
        val key = SPATIAL_GRID_BOUNDS_STATE.format(id)

        file(key).takeIf(File::exists)?.delete()
    }

    override suspend fun deleteSimulationStatisticsState(id: Long) {
        val key = SIMULATION_STATISTICS_STATE.format(id)

        file(key).takeIf(File::exists)?.delete()
    }

    private fun file(key: String) = File(dir, key)

    private fun write(key: String, bytes: ByteArray, tag: String) {
        val targetFile = file(key)

        if (bytes.size > MAX_FILE_SIZE_BYTES) {
            Log.w(TAG, "Skipped caching for $tag: data size (${bytes.size} bytes) exceeds $MAX_FILE_SIZE_MB MB.")
            if (targetFile.exists()) targetFile.delete()
            return
        }

        try {
            targetFile.parentFile?.mkdirs()

            val tempFile = file("$key.tmp")
            tempFile.writeBytes(bytes)
            tempFile.renameTo(targetFile)

        } catch (e: Exception) {
            targetFile.delete()
            file("$key.tmp").delete()
            Log.w(TAG, "Failed to write state for $tag, fileName=${key}", e)
        }
    }

    private fun read(key: String, tag: String): ByteArray? {
        val file = file(key)

        if (!file.exists()) {
            return null
        }

        if (!file.isFile || !file.canRead()) {
            Log.w(TAG, "Failed to load state for $tag: invalid file type or permissions, fileName=${key}")
            return null
        }

        val fileSize = file.length()

        if (fileSize == 0L) {
            file.delete()
            Log.w(TAG, "Deleted empty cache file for $tag, fileName=${key}")
            return null
        }

        if (fileSize > MAX_FILE_SIZE_BYTES) {
            file.delete()
            Log.w(TAG, "Deleted oversized cache file for $tag (exceeded $MAX_FILE_SIZE_MB MB), fileName=${key}")
            return null
        }

        return try {
            file.readBytes()
        } catch (e: Exception) {
            file.delete()
            Log.w(TAG, "Failed to read bytes for $tag, file deleted, fileName=${key}", e)
            null
        }
    }

    private inline fun <reified T> encode(t: T): ByteArray? = try {
        Json.encodeToString<T>(t).toByteArray()
    } catch (e: SerializationException) {
        Log.w(TAG, "Failed to encode for ${T::class.simpleName!!}", e)
        null
    }

    private inline fun <reified T> decode(bytes: ByteArray): T? = try {
        Json.decodeFromString<T>(String(bytes))
    } catch (e: Exception) {
        Log.w(TAG, "Failed to decode for ${T::class.simpleName!!}", e)
        null
    }

    private fun IntArray.toByteArray(): ByteArray {
        val buffer = ByteBuffer.allocate(this.size * 4)
        buffer.asIntBuffer().put(this)
        return buffer.array()
    }

    private fun ByteArray.toIntArray(): IntArray {
        val buffer = ByteBuffer.wrap(this)
        val intArray = IntArray(this.size / 4)
        buffer.asIntBuffer().get(intArray)
        return intArray
    }

}