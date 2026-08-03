package com.calmperson.layout.dynamic_tree.api

interface DynamicTree {
    fun insert(id: Long, minX: Int, minY: Int, maxX: Int, maxY: Int)
    fun remove(id: Long)
    fun move(id: Long, minX: Int, minY: Int, maxX: Int, maxY: Int)
    fun get(minX: Int, minY: Int, maxX: Int, maxY: Int): LongArray
    fun hasCollisionInRegion(id: Long, minX: Int, minY: Int, maxX: Int, maxY: Int): Boolean
    fun destroy()
}