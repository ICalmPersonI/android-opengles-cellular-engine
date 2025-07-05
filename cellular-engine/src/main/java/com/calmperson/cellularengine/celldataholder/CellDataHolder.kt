package com.calmperson.cellularengine.celldataholder


interface CellDataHolder {
    fun get(x: Int, y: Int): CellData?
    fun get(hash: Long): CellData?
}