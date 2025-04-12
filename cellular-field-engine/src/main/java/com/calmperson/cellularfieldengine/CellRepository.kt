package com.calmperson.cellularfieldengine

import com.calmperson.cellularfieldengine.Utils.packCoordinates
import com.calmperson.cellularfieldengine.Utils.unpackCoordinates
import java.util.concurrent.ConcurrentHashMap

class CellRepository(
    val chunkSize: Int
) {

    private val chunks = ConcurrentHashMap<Long, Array<CellState?>>()

    fun put(x: Int, y: Int, cellState: CellState) {
        val (chunkX, chunkY) = getChunkCoordinates(x, y)
        val chunkKey = packCoordinates(chunkX, chunkY)
        val chunk = chunks.computeIfAbsent(chunkKey) { Array(chunkSize * chunkSize) { null } }
        val index = localIndex(x, y, chunkX, chunkY)
        chunk[index] = cellState
    }

    fun get(x: Int, y: Int): CellState? {
        val (chunkX, chunkY) = getChunkCoordinates(x, y)
        val chunkKey = packCoordinates(chunkX, chunkY)
        val chunk = chunks[chunkKey] ?: return null
        val index = localIndex(x, y, chunkX, chunkY)
        return chunk[index]
    }

    fun getChunk(hash: Long): Array<CellState?>? {
        return chunks[hash]
    }

    fun contains(x: Int, y: Int): Boolean {
        val (chunkX, chunkY) = getChunkCoordinates(x, y)
        val chunkKey = packCoordinates(chunkX, chunkY)
        val chunk = chunks[chunkKey] ?: return false
        val index = localIndex(x, y, chunkX, chunkY)
        return chunk[index] != null
    }

    fun forEach(action: (x: Int, y: Int) -> Unit) {
        chunks.forEach { (chunkKey, chunk) ->
            val (chunkX, chunkY) = unpackCoordinates(chunkKey)
            for (i in chunk.indices) {
                val localX = i % chunkSize
                val localY = i / chunkSize
                val x = chunkX * chunkSize + localX
                val y = chunkY * chunkSize + localY
                if (chunk[i] != null) {
                    action(x, y)
                }
            }
        }
    }

    fun clear() {
        chunks.clear()
    }

    private fun getChunkCoordinates(x: Int, y: Int): Pair<Int, Int> {
        return Pair(x.floorDiv(chunkSize), y.floorDiv(chunkSize))
    }

    private fun localIndex(x: Int, y: Int, chunkX: Int, chunkY: Int): Int {
        val localX = x - chunkX * chunkSize
        val localY = y - chunkY * chunkSize
        return localX + localY * chunkSize
    }

}