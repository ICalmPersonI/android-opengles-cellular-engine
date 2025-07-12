package com.calmperson.cellularengine.celldataholder

import com.calmperson.cellularengine.spatialgrid.SpatialHash
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap

/**
 * This class is not thread-safe.
 */
class MutableCellDataHolder : CellDataHolder {

    private val cells = Long2ObjectOpenHashMap<CellData>()

    fun put(x: Int, y: Int, cellData: CellData) {
        val hash = SpatialHash.packCoordinates(x, y)
        cells[hash] = cellData
    }

    fun put(x: Int, y: Int, cellData: CellData?, defaultValue: CellData) {
        val hash = SpatialHash.packCoordinates(x, y)
        cells[hash] = cellData ?: defaultValue
    }

    override fun get(x: Int, y: Int): CellData? {
        val hash = SpatialHash.packCoordinates(x, y)
        return cells[hash]
    }

    fun remove(x: Int, y: Int) {
        val hash = SpatialHash.packCoordinates(x, y)
        cells.remove(hash)
    }


    fun put(hash: Long, cellData: CellData?, defaultValue: CellData) {
        cells[hash] = cellData ?: defaultValue
    }

    fun put(hash: Long, cellData: CellData) {
        cells[hash] = cellData
    }

    override fun get(hash: Long): CellData? {
        return cells[hash]
    }

    fun remove(hash: Long) {
        cells.remove(hash)
    }

    fun clear() {
        cells.clear()
    }

}