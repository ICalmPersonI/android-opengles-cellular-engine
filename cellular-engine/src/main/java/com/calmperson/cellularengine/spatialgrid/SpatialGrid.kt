package com.calmperson.cellularengine.spatialgrid

import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap


interface SpatialGrid {
    fun get(x: Int, y: Int): Boolean
    fun getChunk(hash: Long): BooleanArray?
    fun getCells(): Long2BooleanOpenHashMap
}