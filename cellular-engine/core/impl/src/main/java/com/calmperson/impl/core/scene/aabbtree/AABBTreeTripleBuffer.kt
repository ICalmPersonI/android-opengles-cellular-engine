package com.calmperson.impl.core.scene.aabbtree

import com.calmperson.impl.core.scene.simulation.bounds.MutableSimulationBounds
import com.calmperson.impl.core.triple_buffer.ThreadSafeTripleBuffer

public class AABBTreeTripleBuffer : ThreadSafeTripleBuffer<AABBTree<MutableSimulationBounds>, DynamicAABBTree<MutableSimulationBounds>>() {
    override var active: DynamicAABBTree<MutableSimulationBounds> = DynamicAABBTree()
    override var pending: DynamicAABBTree<MutableSimulationBounds> = DynamicAABBTree()
    override val back: DynamicAABBTree<MutableSimulationBounds> = DynamicAABBTree()

    override suspend fun _update() {
        update()
    }

    override fun update() {
        pending.merge(back)
        hasChanged.set(true)
    }

}