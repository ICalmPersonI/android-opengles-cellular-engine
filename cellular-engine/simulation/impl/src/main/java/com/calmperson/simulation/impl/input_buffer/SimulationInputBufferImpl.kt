package com.calmperson.simulation.impl.input_buffer

import com.calmperson.simulation.api.simulation.input_buffer.SimulationInputBuffer
import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.simulation.api.tile.TileSize
import com.calmperson.simulation.impl.cell_state.CellStateRegistryImpl
import com.calmperson.simulation.impl.spatial_grid.MutableSpatialGrid
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap

class SimulationInputBufferImpl(
    private val tileSize: TileSize,
    private val widthInTiles: Int,
    private val heightInTiles: Int,
    private val capacity: Int
) : SimulationInputBuffer, MutableSimulationInputBuffer {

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

    override suspend fun apply(spatialGrid: SpatialGrid) {
        if (spatialGrid !is MutableSpatialGrid) return

        for (tileX in 0 until widthInTiles) {
            for (tileY in 0 until heightInTiles) {
                val tileIndex = tileY * widthInTiles + tileX
                val tile: ByteArray? = tiles[tileIndex]
                if (tile == null) continue

                for (i in 0 until tileSize.flatSize) {
                    val value = tile[i]
                    if (value == CellStateRegistryImpl.EMPTY_CELL_STATE) continue

                    val localX = i % tileSize.size
                    val localY = i / tileSize.size

                    val x = tileX * tileSize.size + localX
                    val y = tileY * tileSize.size + localY
                    spatialGrid.put(x, y, value)
                }
            }
        }
    }

    override fun put(x: Int, y: Int, value: Byte) {
        if (x < 0 || x >= width || y < 0 || y >= height) return

        val tileX = x shr tileSize.log2
        val tileY = y shr tileSize.log2
        val tileIndex = tileY * widthInTiles + tileX
        isDirty[tileIndex] = true

        val tile: ByteArray = tiles.computeIfAbsent(tileIndex) { k -> createTile() }

        val cellX = (x and (tileSize.size - 1))
        val cellY = (y and (tileSize.size - 1))

        val cellIndex = (cellY shl tileSize.log2) + cellX

        tile[cellIndex] = value
    }

    fun copy(to: SimulationInputBufferImpl) {
        to.clear()

        for ((tileIndex, tile) in tiles.int2ObjectEntrySet()) {
            to.tiles[tileIndex] = tile.copyOf()
        }
    }

    override fun clear() {
        tiles.clear()
        isDirty.fill(true)
    }

    override fun copy(): SimulationInputBuffer {
        val buffer = SimulationInputBufferImpl(tileSize, widthInTiles, heightInTiles, capacity)
        copy(buffer)
        return buffer
    }

    private fun createTile(): ByteArray {
        return ByteArray(tileSize.flatSize) { i -> CellStateRegistryImpl.EMPTY_CELL_STATE }
    }

}