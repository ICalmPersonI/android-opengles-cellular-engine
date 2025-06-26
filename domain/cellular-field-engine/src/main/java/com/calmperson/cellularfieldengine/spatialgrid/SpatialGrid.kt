package com.calmperson.cellularfieldengine.spatialgrid


interface SpatialGrid {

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

    fun get(x: Int, y: Int): Cell?
    fun getChunk(hash: Long): Array<Cell?>?
    fun contains(x: Int, y: Int): Boolean
    fun forEach(action: (x: Int, y: Int, cell: Cell) -> Unit)

    fun packCoordinates(x: Int, y: Int): Long {
        return (x.toLong() shl 32) or (y.toLong() and 0xFFFFFFFFL)
    }

    fun unpackCoordinates(hash: Long): Pair<Int, Int> {
        val x = (hash shr 32).toInt()
        val y = (hash and 0xFFFFFFFFL).toInt()
        return Pair(x, y)
    }
}