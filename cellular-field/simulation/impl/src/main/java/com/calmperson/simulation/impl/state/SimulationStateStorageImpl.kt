package com.calmperson.simulation.impl.state

import android.content.Context
import android.util.Log
import com.calmperson.simulation.api.state.SimulationStateStorage
import com.calmperson.simulation.api.state.SimulationStatisticsState
import com.calmperson.simulation.api.state.SpatialGridState
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.File

class SimulationStateStorageImpl(
    context: Context
) : SimulationStateStorage {

    companion object {
        private val TAG = SimulationStateStorage::class.simpleName!!

        private const val DIR_NAME = "simulation_state_storage"

        private const val SPATIAL_GRID_FIELD_STATE = "spatial_grid_state.bin"
        private const val SIMULATION_STATISTICS_STATE = "simulation_statistics_state.bin"

        private const val MAX_FILE_SIZE_MB = 256
        private const val MAX_FILE_SIZE_BYTES = MAX_FILE_SIZE_MB * 1024 * 1024
    }

    private val dir = File(context.cacheDir, DIR_NAME)

    override suspend fun putSpatialGridState(state: SpatialGridState) {
        write(
            key = SPATIAL_GRID_FIELD_STATE,
            bytes = state.field,
            tag = SpatialGridState::class.simpleName!!
        )
    }

    override suspend fun putSimulationStatisticsState(state: SimulationStatisticsState) {
        if (state !is SimulationStatisticsStateImpl) throw IllegalStateException()

        val bytes = encode(SIMULATION_STATISTICS_STATE) ?: return

        write(SIMULATION_STATISTICS_STATE, bytes, SimulationStatisticsState::class.simpleName!!)
    }

    override suspend fun getSpatialGridState(): SpatialGridState? {
        val fieldContent = read(
            key = SPATIAL_GRID_FIELD_STATE,
            tag = SpatialGridState::class.simpleName!!
        ) ?: return null

        return SpatialGridStateImpl(
            field = fieldContent
        )
    }

    override suspend fun getSimulationStatisticsState(): SimulationStatisticsState? {
        val bytes = read(
            key = SIMULATION_STATISTICS_STATE,
            tag = SimulationStatisticsState::class.simpleName!!
        ) ?: return null

        val result = decode<SimulationStatisticsStateImpl>(bytes)

        if (result == null) {
            deleteSimulationStatisticsState()
        }

        return result
    }

    override suspend fun deleteSpatialGridState() {
        file(SPATIAL_GRID_FIELD_STATE).takeIf(File::exists)?.delete()
    }

    override suspend fun deleteSimulationStatisticsState() {
        file(SIMULATION_STATISTICS_STATE).takeIf(File::exists)?.delete()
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

}