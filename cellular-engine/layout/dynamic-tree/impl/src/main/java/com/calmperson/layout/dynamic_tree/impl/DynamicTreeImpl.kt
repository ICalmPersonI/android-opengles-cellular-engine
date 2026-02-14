package com.calmperson.layout.dynamic_tree.impl

import com.calmperson.layout.dynamic_tree.api.DynamicTree
import java.util.concurrent.ConcurrentHashMap

class DynamicTreeImpl : DynamicTree {

    companion object {
        init {
            System.loadLibrary("dynamic_tree")
        }
    }

    override val handle: Long
    private val proxyIdMap = ConcurrentHashMap<Long, Int>()

    constructor() {
        this.handle = create()
    }

    override suspend fun insert(id: Long, minX: Int, minY: Int, maxX: Int, maxY: Int) {
        val proxyId = insert(handle, id, minX, minY, maxX, maxY)
        proxyIdMap[id] = proxyId
    }

    override suspend fun remove(id: Long) {
        proxyIdMap.remove(id)?.let { proxyId ->
            remove(handle, proxyId)
        }
    }

    override suspend fun move(id: Long, minX: Int, minY: Int, maxX: Int, maxY: Int) {
        proxyIdMap[id]?.let { proxyId ->
            move(handle, proxyId, minX, minY, maxX, maxY)
        }
    }

    override suspend fun get(minX: Int, minY: Int, maxX: Int, maxY: Int): LongArray {
        return get(handle, minX, minY, maxX, maxY)
    }

    override suspend fun hasCollisionInRegion(id: Long, minX: Int, minY: Int, maxX: Int, maxY: Int): Boolean {
        return proxyIdMap[id]?.let { proxyId ->
            hasCollisionInRegion(handle, proxyId, minX, minY, maxX, maxY)
        } ?: false
    }

    override fun destroy() {
        destroy(handle)
    }

    private external fun create(): Long
    private external fun insert(handle: Long, id: Long, minX: Int, minY: Int, maxX: Int, maxY: Int): Int
    private external fun remove(handle: Long, proxyId: Int)
    private external fun move(handle: Long, proxyId: Int, minX: Int, minY: Int, maxX: Int, maxY: Int)
    private external fun get(handle: Long, minX: Int, minY: Int, maxX: Int, maxY: Int): LongArray
    private external fun hasCollisionInRegion(handle: Long, proxyId: Int, minX: Int, minY: Int, maxX: Int, maxY: Int): Boolean
    private external fun destroy(handle: Long)

}