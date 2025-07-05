package com.calmperson.cellularfield.celldataholder


interface CellDataHolder {
    fun get(x: Int, y: Int): CellData?
    fun get(hash: Long): CellData?
}