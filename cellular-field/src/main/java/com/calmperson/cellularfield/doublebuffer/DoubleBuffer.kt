package com.calmperson.cellularfield.doublebuffer

import com.calmperson.cellularfield.spatialgrid.MutableSpatialGrid
import com.calmperson.cellularfield.spatialgrid.SpatialGrid
import com.calmperson.cellularfield.spatialgrid.SpatialHash

class DoubleBuffer(chunkSize: Int) {

    @Volatile private var _currentGrid: MutableSpatialGrid = MutableSpatialGrid(chunkSize)
    private var _nextGrid: MutableSpatialGrid = MutableSpatialGrid(chunkSize)

    val currentGrid: SpatialGrid
        get() = _currentGrid

    fun update(cells: LongArray) {
        _nextGrid.clear()
        for (hash in cells) {
            if (hash == Long.MAX_VALUE) continue
            val x = SpatialHash.unpackX(hash)
            val y = SpatialHash.unpackY(hash)
            _nextGrid.put(x, y)
        }
        swap()
    }

    private fun swap() {
        val temp = _currentGrid
        _currentGrid = _nextGrid
        _nextGrid = temp
    }

}