package com.calmperson.layout.dynamic_tree.impl

import com.calmperson.layout.dynamic_tree.api.DynamicTree
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap

internal class DynamicTreeImpl : DynamicTree {

    companion object {
        init {
            System.loadLibrary("dynamic_tree")
        }
    }

    private var handle: Long
    private val proxyIdMap = Long2IntOpenHashMap()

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

    override fun insert(id: Long, minX: Int, minY: Int, maxX: Int, maxY: Int) {
        assertUseAfterFree()
        val proxyId = insert(handle, id, minX, minY, maxX, maxY)
        proxyIdMap.put(id, proxyId)
    }

    override fun remove(id: Long) {
        assertUseAfterFree()
        if (!proxyIdMap.containsKey(id)) return
        val proxyId = proxyIdMap.remove(id)
        remove(handle, proxyId)
    }

    override fun move(id: Long, minX: Int, minY: Int, maxX: Int, maxY: Int) {
        assertUseAfterFree()
        if (!proxyIdMap.containsKey(id)) return
        val proxyId = proxyIdMap.get(id)
        move(handle, proxyId, minX, minY, maxX, maxY)
    }

    override fun get(minX: Int, minY: Int, maxX: Int, maxY: Int): LongArray {
        assertUseAfterFree()
        return get(handle, minX, minY, maxX, maxY)
    }

    override fun hasCollisionInRegion(id: Long, minX: Int, minY: Int, maxX: Int, maxY: Int): Boolean {
        assertUseAfterFree()
        if (!proxyIdMap.containsKey(id)) return false
        val proxyId = proxyIdMap.get(id)
        return hasCollisionInRegion(handle, proxyId, minX, minY, maxX, maxY)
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