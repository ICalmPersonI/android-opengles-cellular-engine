package com.calmperson.spatial_grid.impl.context.input_buffer

import com.calmperson.spatial_grid.api.SpatialGridInputBuffer
import com.calmperson.spatial_grid.api.tile.TileArray
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap

internal class SpatialGridInputBufferImpl(
    private val size: TileArray,
    private val capacity: Int
) : SpatialGridInputBuffer {

    private val width: TileArray
        get() = size
    private val height: TileArray
        get() = size

    private companion object {
        private const val INPUT_BUFFER_LOAD_FACTOR = 0.75f
    }

    private val tiles = Int2ObjectLinkedOpenHashMap<ByteArray>(capacity, INPUT_BUFFER_LOAD_FACTOR)
    private val masks = Int2ObjectLinkedOpenHashMap<ByteArray>(capacity, INPUT_BUFFER_LOAD_FACTOR)

    override fun isEmpty(): Boolean {
        return tiles.isEmpty()
    }

    override fun getTile(tileX: Int, tileY: Int): ByteArray? {
        val tileIndex = tileY * width.tileCount + tileX
        return tiles.get(tileIndex)
    }

    override fun getTileVisibilityMask(tileX: Int, tileY: Int): ByteArray? {
        val tileIndex = tileY * width.tileCount + tileX
        return masks.get(tileIndex)
    }

    fun apply(buffer: ByteArray) {
        val expectedSize = width.length * height.length

        if (buffer.size != expectedSize) {
            throw IllegalStateException("Buffer size (${buffer.size}) does not match the expected size ($expectedSize).")
        }

        val tileSize = size.tileSize

        for (tileY in 0 until height.tileCount) {
            val bufferStartY = tileY * tileSize

            for (tileX in 0 until width.tileCount) {
                val tileIndex = tileY * width.tileCount + tileX
                val tile = tiles[tileIndex] ?: continue
                val mask = masks[tileIndex] ?: continue

                val bufferStartX = tileX * tileSize

                for (row in 0 until tileSize) {
                    val tileRowOffset = row * tileSize
                    val bufferRowOffset = (bufferStartY + row) * width.length

                    for (column in 0 until tileSize) {
                        val color = tile[tileRowOffset + column]
                        val isVisible = mask[tileRowOffset + column] != 0.toByte()

                        if (isVisible) {
                            buffer[bufferRowOffset + bufferStartX + column] = color
                        }
                    }
                }
            }
        }

    }

    fun put(x: Int, y: Int, value: UByte) {
        if (x < 0 || x >= width.length || y < 0 || y >= height.length) return

        val tileX = x shr size.log2
        val tileY = y shr size.log2
        val tileIndex = tileY * width.tileCount + tileX

        val tile: ByteArray = tiles.computeIfAbsent(tileIndex) { _ -> ByteArray(size.flatSize) }
        val mask: ByteArray = masks.computeIfAbsent(tileIndex) { _ -> ByteArray(size.flatSize) }

        val cellX = (x and (size.tileSize - 1))
        val cellY = (y and (size.tileSize - 1))

        val cellIndex = (cellY shl size.log2) + cellX

        tile[cellIndex] = value.toByte()
        mask[cellIndex] = 1
    }

    fun copy(to: SpatialGridInputBufferImpl) {
        to.clear()

        for ((tileIndex, tile) in tiles.int2ObjectEntrySet()) {
            to.tiles[tileIndex] = tile.copyOf()
        }

        for ((tileIndex, mask) in masks.int2ObjectEntrySet()) {
            to.masks[tileIndex] = mask.copyOf()
        }
    }

    fun clear() {
        tiles.clear()
        masks.clear()
    }

    override fun copy(): SpatialGridInputBufferImpl {
        val buffer = SpatialGridInputBufferImpl(size, capacity)
        copy(buffer)
        return buffer
    }

}