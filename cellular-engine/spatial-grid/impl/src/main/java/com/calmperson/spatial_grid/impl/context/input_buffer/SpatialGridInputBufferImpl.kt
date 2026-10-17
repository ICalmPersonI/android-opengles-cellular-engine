package com.calmperson.spatial_grid.impl.context.input_buffer

import com.calmperson.spatial_grid.api.SpatialGridInputBuffer
import com.calmperson.spatial_grid.api.tile.TileArray
import it.unimi.dsi.fastutil.ints.Int2ObjectLinkedOpenHashMap

internal class SpatialGridInputBufferImpl(
    private val size: TileArray,
    private val capacity: Int
) : SpatialGridInputBuffer {

    data class TileBounds(
        val x: Int, val y: Int,
        val width: Int, val height: Int
    )

    private val width: TileArray
        get() = size
    private val height: TileArray
        get() = size

    val bufferSize: Int
        get() = _bufferSize

    private companion object {
        private const val INPUT_BUFFER_LOAD_FACTOR = 0.75f
    }

    private var _bufferSize = 0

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

    fun getTileBounds(): List<TileBounds> {
        val result = mutableListOf<TileBounds>()
        for (entry in tiles.int2ObjectEntrySet()) {
            val tileIndex = entry.intKey
            val tileX = tileIndex and (width.tileCount - 1)
            val tileY = tileIndex / width.tileCount
            result.add(TileBounds(tileX, tileY, width.tileSize, height.tileSize))
        }
        return result
    }

    fun apply(dst: List<ByteArray>) {
        if (dst.size != tiles.size) throw IllegalStateException()

        var i = 0
        for (entry in tiles.int2ObjectEntrySet()) {
            val tileIndex = entry.intKey
            val mask = masks[tileIndex]

            val srcTile = entry.value
            val dstTile = dst[i]

            val srcTileSize = srcTile.size
            val dstTileSize = dstTile.size

            if (srcTileSize != dstTileSize) throw IllegalStateException()

            var j = 0
            while (j < srcTileSize) {
                if (mask[j] == 1.toByte()) {
                    dstTile[j] = srcTile[j]
                }

                j++
            }

            i++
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

        if (tiles.size > capacity) {
            tiles.removeLast()
            masks.removeLast()
        }

        _bufferSize = tiles.size * (size.tileSize * size.tileSize)
    }

    fun copy(to: SpatialGridInputBufferImpl) {
        to.clear()

        for ((tileIndex, tile) in tiles.int2ObjectEntrySet()) {
            to.tiles[tileIndex] = tile.copyOf()
            to._bufferSize
        }

        for ((tileIndex, mask) in masks.int2ObjectEntrySet()) {
            to.masks[tileIndex] = mask.copyOf()
        }

        to._bufferSize = this._bufferSize
    }

    fun clear() {
        tiles.clear()
        masks.clear()
        _bufferSize = 0
    }

    override fun copy(): SpatialGridInputBufferImpl {
        val buffer = SpatialGridInputBufferImpl(size, capacity)
        copy(buffer)
        return buffer
    }

}