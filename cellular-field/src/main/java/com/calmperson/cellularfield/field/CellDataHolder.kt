package com.calmperson.cellularfield.field

import com.badlogic.gdx.scenes.scene2d.ui.Cell
import com.calmperson.cellularfield.spatialgrid.SpatialHash.packCoordinates
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap

class CellDataHolder {

    private val cells = Long2ObjectOpenHashMap<CellData>()

    fun put(x: Int, y: Int, cellData: CellData) {
        val hash = packCoordinates(x, y)
        cells[hash] = cellData
    }

    fun get(x: Int, y: Int): CellData? {
        val hash = packCoordinates(x, y)
        return cells[hash]
    }

    fun remove(x: Int, y: Int) {
        val hash = packCoordinates(x, y)
        cells.remove(hash)
    }

    internal fun put(hash: Long, cellData: CellData?, defaultValue: CellData) {
        cells[hash] = cellData ?: defaultValue
    }

    internal fun get(hash: Long): CellData? {
        return cells[hash]
    }

    internal fun remove(hash: Long, cellData: CellData) {
        cells.remove(hash)
    }

    fun clear() {
        cells.clear()
    }

}