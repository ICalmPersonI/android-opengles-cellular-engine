package com.calmperson.cellularfield.spatialgrid

class DoubleBuffer(chunkSize: Int) {

    @Volatile private var _grid: MutableSpatialGrid = MutableSpatialGrid(chunkSize)
    private var _nextGrid: MutableSpatialGrid = MutableSpatialGrid(chunkSize)

    val grid: SpatialGrid
        get() = _grid

    fun update(cells: LongArray) {
        _nextGrid.clear()
        for (hash in cells) {
            if (hash == Long.MAX_VALUE) continue
            val (x, y) = SpatialGrid.Companion.unpackCoordinates(hash)
            _nextGrid.put(x, y)
        }
        swap()
    }

    private fun swap() {
        val temp = _grid
        _grid = _nextGrid
        _nextGrid = temp
    }

}