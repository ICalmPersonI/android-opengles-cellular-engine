package com.calmperson.simulation.api.native_ops

interface CellStateCounter {
    fun count(textureDataPtr: Long, textureWidth: Int, textureHeight: Int, cellStateNumber: Int): IntArray
}