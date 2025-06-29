package com.calmperson.cellularfield.spatialgrid


interface SpatialGrid {
    fun get(x: Int, y: Int): Cell?
    fun getChunk(hash: Long): Array<Cell?>?
    fun contains(x: Int, y: Int): Boolean
    fun getCells(): List<Cell>
    fun forEach(action: (x: Int, y: Int, cell: Cell) -> Unit)
}