package com.calmperson.cellularengine.celldataholder

import com.calmperson.cellularengine.celldataholder.CellData.Companion.pack
import com.calmperson.cellularengine.celldataholder.CellData.Companion.unpack
import com.calmperson.cellularengine.spatialgrid.SpatialHash
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap

/**
 * This class is not thread-safe.
 */
class MutableCellDataHolder : CellDataHolder {

    private val cells = Long2LongOpenHashMap()

    fun put(x: Int, y: Int, value: CellData) {
        val hash = SpatialHash.packCoordinates(x, y)
        cells.put(hash, value.pack())
    }

    fun put(x: Int, y: Int, value: CellData?, defaultValue: CellData) {
        val hash = SpatialHash.packCoordinates(x, y)
        cells.put(hash, value?.pack() ?: defaultValue.pack())
    }

    fun putRaw(x: Int, y: Int, value: Long) {
        val hash = SpatialHash.packCoordinates(x, y)
        cells.put(hash, value)
    }

    fun putRaw(x: Int, y: Int, value: Long?, defaultValue: CellData) {
        val hash = SpatialHash.packCoordinates(x, y)
        cells.put(hash, value ?: defaultValue.pack())
    }

    override fun get(x: Int, y: Int): CellData? {
        val hash = SpatialHash.packCoordinates(x, y)
        if (!cells.containsKey(hash)) return null
        return unpack(cells.get(hash))
    }

    override fun getRaw(x: Int, y: Int): Long? {
        val hash = SpatialHash.packCoordinates(x, y)
        if (!cells.containsKey(hash)) return null
        return cells.get(hash)
    }

    fun remove(x: Int, y: Int) {
        val hash = SpatialHash.packCoordinates(x, y)
        cells.remove(hash)
    }




    fun put(hash: Long, value: CellData) {
        cells.put(hash, value.pack())
    }

    fun put(hash: Long, value: CellData?, defaultValue: CellData) {
        cells.put(hash, value?.pack() ?: defaultValue.pack())
    }

    fun putRaw(hash: Long, value: Long) {
        cells.put(hash, value)
    }

    fun putRaw(hash: Long, value: Long?, defaultValue: CellData) {
        cells.put(hash, value ?: defaultValue.pack())
    }

    override fun get(hash: Long): CellData? {
        if (!cells.containsKey(hash)) return null
        return unpack(cells.get(hash))
    }

    override fun getRaw(hash: Long): Long? {
        if (!cells.containsKey(hash)) return null
        return cells.get(hash)
    }

    fun remove(hash: Long) {
        cells.remove(hash)
    }

    fun clear() {
        cells.clear()
    }

}