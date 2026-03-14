package com.calmperson.spatial_grid.impl.instance.input_buffer

import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable
import com.calmperson.spatial_grid.api.SpatialGridInputBuffer
import com.calmperson.spatial_grid.api.tile.TileSize
import com.calmperson.spatial_grid.impl.instance.grid.SpatialGridImpl
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap

internal class SpatialGridInputBufferImpl(
    override val tileSize: TileSize,
    private val widthInTiles: Int,
    private val heightInTiles: Int,
    private val capacity: Int
) : SpatialGridInputBuffer {

    private companion object {
        private const val INPUT_BUFFER_LOAD_FACTOR = 0.75f
    }

    private val width = tileSize.size * widthInTiles
    private val height = tileSize.size * heightInTiles

    private val tiles = Int2ObjectLinkedOpenHashMap<ByteArray>(capacity, INPUT_BUFFER_LOAD_FACTOR)
    private val isDirty = BooleanArray(widthInTiles * heightInTiles)

    override fun isEmpty(): Boolean {
        return tiles.isEmpty()
    }

    override fun getTile(tileX: Int, tileY: Int): ByteArray? {
        val tileIndex = tileY * widthInTiles + tileX
        return tiles.get(tileIndex)
    }

    fun apply(spatialGrid: SpatialGridImpl) {
        for (tileX in 0 until widthInTiles) {
            for (tileY in 0 until heightInTiles) {
                val tileIndex = tileY * widthInTiles + tileX
                val tile: ByteArray = tiles[tileIndex] ?: continue

                val xOffset = tileX * tileSize.size
                val yOffset = tileY * tileSize.size
                spatialGrid.put(xOffset, yOffset, tile)
            }
        }
    }

    fun put(x: Int, y: Int, value: UByte) {
        if (x < 0 || x >= width || y < 0 || y >= height) return

        val tileX = x shr tileSize.log2
        val tileY = y shr tileSize.log2
        val tileIndex = tileY * widthInTiles + tileX
        isDirty[tileIndex] = true

        val tile: ByteArray = tiles.computeIfAbsent(tileIndex) { _ -> createTile() }

        val cellX = (x and (tileSize.size - 1))
        val cellY = (y and (tileSize.size - 1))

        val cellIndex = (cellY shl tileSize.log2) + cellX

        tile[cellIndex] = value.toByte()
    }

    fun copy(to: SpatialGridInputBufferImpl) {
        to.clear()

        for ((tileIndex, tile) in tiles.int2ObjectEntrySet()) {
            to.tiles[tileIndex] = tile.copyOf()
        }
    }

    fun clear() {
        tiles.clear()
        isDirty.fill(true)
    }

    override fun copy(): SpatialGridInputBufferImpl {
        val buffer = SpatialGridInputBufferImpl(tileSize, widthInTiles, heightInTiles, capacity)
        copy(buffer)
        return buffer
    }

    private fun createTile(): ByteArray {
        return ByteArray(tileSize.flatSize) { CellStateColorTable.EMPTY_CELL_COLOR_ID.toByte() }
    }

}