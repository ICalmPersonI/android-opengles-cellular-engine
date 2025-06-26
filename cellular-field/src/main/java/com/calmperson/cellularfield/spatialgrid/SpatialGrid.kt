package com.calmperson.cellularfield.spatialgrid


interface SpatialGrid {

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