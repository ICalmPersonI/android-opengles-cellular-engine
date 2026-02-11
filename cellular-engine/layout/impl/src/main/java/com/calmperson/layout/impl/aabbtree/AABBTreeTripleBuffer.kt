package com.calmperson.layout.impl.aabbtree

import com.calmperson.layout.impl.simulation_bounds.MutableSimulationBounds
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer
import kotlinx.coroutines.sync.withLock

internal class AABBTreeTripleBuffer : ThreadSafeTripleBuffer<AABBTree<MutableSimulationBounds>, DynamicAABBTree<MutableSimulationBounds>>() {
    override var active: DynamicAABBTree<MutableSimulationBounds> = DynamicAABBTree()
    override var pending: DynamicAABBTree<MutableSimulationBounds> = DynamicAABBTree()
    override val back: DynamicAABBTree<MutableSimulationBounds> = DynamicAABBTree()

    override suspend fun update() = mutex.withLock {
        pending.merge(back)
        hasChanged.set(true)
    }

    override fun dispose() { }

}