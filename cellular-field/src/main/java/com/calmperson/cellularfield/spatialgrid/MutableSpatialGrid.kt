package com.calmperson.cellularfield.spatialgrid

import com.calmperson.cellularfield.Utils.packCoordinates
import com.calmperson.cellularfield.Utils.unpackCoordinates

/**
 * This class is not thread-safe.
 */
class MutableSpatialGrid(
    val chunkSize: Int
) : SpatialGrid {

    private val chunks = HashMap<Long, Array<Cell?>>()
    private val cells = mutableListOf<Cell>()

    fun put(x: Int, y: Int, cell: Cell) {
        cells.add(cell)
        val (chunkX, chunkY) = getChunkCoordinates(x, y)
        val chunkKey = packCoordinates(chunkX, chunkY)
        val chunk = chunks.computeIfAbsent(chunkKey) { createChunk() }
        val index = localIndex(x, y, chunkX, chunkY)
        chunk[index] = cell
    }

    fun clear() {
        chunks.clear()
        cells.clear()
    }

    override fun get(x: Int, y: Int): Cell? {
        val (chunkX, chunkY) = getChunkCoordinates(x, y)
        val chunkKey = packCoordinates(chunkX, chunkY)
        val chunk = chunks[chunkKey] ?: return null
        val index = localIndex(x, y, chunkX, chunkY)
        return chunk[index]
    }

    override fun getChunk(hash: Long): Array<Cell?>? {
        return chunks[hash]
    }

    override fun contains(x: Int, y: Int): Boolean {
        val (chunkX, chunkY) = getChunkCoordinates(x, y)
        val chunkKey = packCoordinates(chunkX, chunkY)
        val chunk = chunks[chunkKey] ?: return false
        val index = localIndex(x, y, chunkX, chunkY)
        return chunk[index] != null
    }

    override fun getCells(): List<Cell> = cells

    override fun forEach(action: (x: Int, y: Int, cell: Cell) -> Unit) {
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