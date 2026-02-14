package com.calmperson.layout.dynamic_tree.api

interface DynamicTree {

    val handle: Long
    suspend fun insert(id: Long, minX: Int, minY: Int, maxX: Int, maxY: Int)
    suspend fun remove(id: Long)
    suspend fun move(id: Long, minX: Int, minY: Int, maxX: Int, maxY: Int)
    suspend fun get(minX: Int, minY: Int, maxX: Int, maxY: Int): LongArray
    suspend fun hasCollisionInRegion(id: Long, minX: Int, minY: Int, maxX: Int, maxY: Int): Boolean
    fun destroy()
}