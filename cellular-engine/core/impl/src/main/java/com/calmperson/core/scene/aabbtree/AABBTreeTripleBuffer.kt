package com.calmperson.core.scene.aabbtree

import com.calmperson.core.triplebuffer.ThreadSafeTripleBuffer

public class AABBTreeTripleBuffer : ThreadSafeTripleBuffer<AABBTreeImpl, DynamicAABBTree>() {
    override var active: DynamicAABBTree = DynamicAABBTree()
    override var pending: DynamicAABBTree = DynamicAABBTree()
    override val back: DynamicAABBTree = DynamicAABBTree()

    override fun update() {
        pending.merge(back)
        hasChanged.set(true)
    }

}