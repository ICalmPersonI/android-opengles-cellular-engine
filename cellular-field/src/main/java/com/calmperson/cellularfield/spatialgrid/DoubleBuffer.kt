package com.calmperson.cellularfield.spatialgrid

/**
 * This class is thread-safe.
 */
class DoubleBuffer(chunkSize: Int) {

    @Volatile private var _grid: MutableSpatialGrid = MutableSpatialGrid(chunkSize)
    private var _nextGrid: MutableSpatialGrid = MutableSpatialGrid(chunkSize)

    val grid: SpatialGrid
        get() = _grid

    fun update(block: (MutableSpatialGrid) -> Unit) {
        _nextGrid.clear()
        block(_nextGrid)
        swap()
    }

    private fun swap() {
        val temp = _grid
        _grid = _nextGrid
        _nextGrid = temp
    }

}