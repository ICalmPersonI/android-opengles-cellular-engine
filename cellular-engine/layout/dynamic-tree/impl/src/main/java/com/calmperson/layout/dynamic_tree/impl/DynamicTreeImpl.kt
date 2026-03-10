package com.calmperson.layout.dynamic_tree.impl

import com.calmperson.layout.dynamic_tree.api.DynamicTree
import java.util.concurrent.ConcurrentHashMap

internal class DynamicTreeImpl : DynamicTree {

    companion object {
        init {
            System.loadLibrary("dynamic_tree")
        }
    }

    private var handle: Long
    private val proxyIdMap = ConcurrentHashMap<Long, Int>()

    constructor() {
        this.handle = create()
        if (handle == 0L) {
            throw IllegalStateException("${this::class.simpleName} creation failed.")
        }
    }

    fun getHandle(): Long {
        assertUseAfterFree()
        return handle
    }

    override suspend fun insert(id: Long, minX: Int, minY: Int, maxX: Int, maxY: Int) {
        assertUseAfterFree()
        val proxyId = insert(handle, id, minX, minY, maxX, maxY)
        proxyIdMap[id] = proxyId
    }

    override suspend fun remove(id: Long) {
        assertUseAfterFree()
        proxyIdMap.remove(id)?.let { proxyId ->
            remove(handle, proxyId)
        }
    }

    override suspend fun move(id: Long, minX: Int, minY: Int, maxX: Int, maxY: Int) {
        assertUseAfterFree()
        proxyIdMap[id]?.let { proxyId ->
            move(handle, proxyId, minX, minY, maxX, maxY)
        }
    }

    override suspend fun get(minX: Int, minY: Int, maxX: Int, maxY: Int): LongArray {
        assertUseAfterFree()
        return get(handle, minX, minY, maxX, maxY)
    }

    override suspend fun hasCollisionInRegion(id: Long, minX: Int, minY: Int, maxX: Int, maxY: Int): Boolean {
        assertUseAfterFree()
        return proxyIdMap[id]?.let { proxyId ->
            hasCollisionInRegion(handle, proxyId, minX, minY, maxX, maxY)
        } ?: false
    }

    override fun destroy() {
        assertUseAfterFree()
        destroy(handle)
        handle = 0L
    }

    private fun assertUseAfterFree() {
        if (handle == 0L) {
            throw  IllegalStateException("${this::class.simpleName} has been destroyed.")
        }
    }

    private external fun create(): Long
    private external fun insert(handle: Long, id: Long, minX: Int, minY: Int, maxX: Int, maxY: Int): Int
    private external fun remove(handle: Long, proxyId: Int)
    private external fun move(handle: Long, proxyId: Int, minX: Int, minY: Int, maxX: Int, maxY: Int)
    private external fun get(handle: Long, minX: Int, minY: Int, maxX: Int, maxY: Int): LongArray
    private external fun hasCollisionInRegion(handle: Long, proxyId: Int, minX: Int, minY: Int, maxX: Int, maxY: Int): Boolean
    private external fun destroy(handle: Long)

}