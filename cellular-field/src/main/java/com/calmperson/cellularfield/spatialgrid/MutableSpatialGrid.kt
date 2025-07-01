package com.calmperson.cellularfield.spatialgrid

import com.calmperson.cellularfield.spatialgrid.SpatialGrid.Companion.packCoordinates
import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap

/**
 * This class is not thread-safe.
 */
class MutableSpatialGrid(
    val chunkSize: Int
) : SpatialGrid {

    private val chunks = Long2ObjectOpenHashMap<BooleanArray>()
    private val cells = Long2BooleanOpenHashMap() // Only for read

    fun put(x: Int, y: Int) {
        val (chunkX, chunkY) = getChunkXY(x, y)
        val chunkHash = packCoordinates(chunkX, chunkY)
        if (chunks[chunkHash] == null) chunks[chunkHash] = createChunk()
        val chunk = chunks[chunkHash ]
        val index = localIndex(x, y, chunkX, chunkY)
        chunk[index] = true

        val cellHash = packCoordinates(x, y)
        cells[cellHash] = true
    }

    fun clear() {
        chunks.clear()
        cells.clear()
    }

    override fun get(x: Int, y: Int): Boolean {
        val (chunkX, chunkY) = getChunkXY(x, y)
        val hash = packCoordinates(chunkX, chunkY)
        val chunk = chunks[hash] ?: return false
        val index = localIndex(x, y, chunkX, chunkY)
        return chunk[index]
    }

    override fun getChunk(hash: Long): BooleanArray? {
        return chunks[hash]
    }

    override fun getCells(): Long2BooleanOpenHashMap = cells

    private fun createChunk(): BooleanArray {
        return BooleanArray(chunkSize * chunkSize)
    }

    private fun getChunkXY(globalX: Int, globalY: Int): Pair<Int, Int> {
        return Pair(globalX.floorDiv(chunkSize), globalY.floorDiv(chunkSize))
    }

    private fun localIndex(globalX: Int, globalY: Int, chunkX: Int, chunkY: Int): Int {
        val localX = globalX - chunkX * chunkSize
        val localY = globalY - chunkY * chunkSize
        return localX + localY * chunkSize
    }

}