package com.calmperson.cellularfield.spatialgrid

import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap


interface SpatialGrid {
    fun get(x: Int, y: Int): Boolean
    fun getChunk(hash: Long): BooleanArray?
    fun getCells(): Long2BooleanOpenHashMap

    companion object {
        fun packCoordinates(x: Int, y: Int): Long {
            return (x.toLong() shl 32) or (y.toLong() and 0xFFFFFFFFL)
        }

        fun unpackCoordinates(hash: Long): Pair<Int, Int> {
            val x = (hash shr 32).toInt()
            val y = (hash and 0xFFFFFFFFL).toInt()
            return Pair(x, y)
        }
    }

}