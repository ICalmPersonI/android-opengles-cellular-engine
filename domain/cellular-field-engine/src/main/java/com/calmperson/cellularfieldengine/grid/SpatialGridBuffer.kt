package com.calmperson.cellularfieldengine.grid

class SpatialGridBuffer(val chunkSize: Int) {

    @Volatile private var _grid: SpatialGrid = SpatialGrid(chunkSize)
    private var _nextGrid: SpatialGrid = SpatialGrid(chunkSize)

    val grid: SpatialGrid
        get() = _grid
    val nextGrid: SpatialGrid
        get() = _nextGrid

    fun update() {
        val temp = _grid
        _grid = _nextGrid
        _nextGrid = temp
    }

}