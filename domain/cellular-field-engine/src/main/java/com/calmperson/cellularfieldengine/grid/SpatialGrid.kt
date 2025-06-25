package com.calmperson.cellularfieldengine.grid

import com.calmperson.cellularfieldengine.Utils.packCoordinates
import com.calmperson.cellularfieldengine.Utils.unpackCoordinates
import java.util.concurrent.ConcurrentHashMap

/**
 * This class is thread-safe.
 */
class SpatialGrid(
    val chunkSize: Int
) {

    private val chunks = ConcurrentHashMap<Long, Array<Cell?>>()

    fun put(x: Int, y: Int, cell: Cell) {
        val (chunkX, chunkY) = getChunkCoordinates(x, y)
        val chunkKey = packCoordinates(chunkX, chunkY)
        val chunk = chunks.computeIfAbsent(chunkKey) { createChunk() }
        val index = localIndex(x, y, chunkX, chunkY)
        chunk[index] = cell
    }

    fun get(x: Int, y: Int): Cell? {
        val (chunkX, chunkY) = getChunkCoordinates(x, y)
        val chunkKey = packCoordinates(chunkX, chunkY)
        val chunk = chunks[chunkKey] ?: return null
        val index = localIndex(x, y, chunkX, chunkY)
        return chunk[index]
    }

    fun getChunk(hash: Long): Array<Cell?>? {
        return chunks[hash]
    }

    fun contains(x: Int, y: Int): Boolean {
        val (chunkX, chunkY) = getChunkCoordinates(x, y)
        val chunkKey = packCoordinates(chunkX, chunkY)
        val chunk = chunks[chunkKey] ?: return false
        val index = localIndex(x, y, chunkX, chunkY)
        return chunk[index] != null
    }

    fun forEach(action: (x: Int, y: Int, cell: Cell) -> Unit) {
        chunks.forEach { (chunkKey, chunk) ->
            val (chunkX, chunkY) = unpackCoordinates(chunkKey)
            for (i in chunk.indices) {
                val localX = i % chunkSize
                val localY = i / chunkSize
                val x = chunkX * chunkSize + localX
                val y = chunkY * chunkSize + localY
                if (chunk[i] == null) continue
                action(x, y, chunk[i]!!)
            }
        }
    }

    fun clear() {
        chunks.clear()
    }

    private fun getChunkCoordinates(x: Int, y: Int): Pair<Int, Int> {
        return Pair(x.floorDiv(chunkSize), y.floorDiv(chunkSize))
    }

    private fun createChunk(): Array<Cell?> {
        return Array<Cell?>(chunkSize * chunkSize) { null }
    }

    private fun localIndex(x: Int, y: Int, chunkX: Int, chunkY: Int): Int {
        val localX = x - chunkX * chunkSize
        val localY = y - chunkY * chunkSize
        return localX + localY * chunkSize
    }

}