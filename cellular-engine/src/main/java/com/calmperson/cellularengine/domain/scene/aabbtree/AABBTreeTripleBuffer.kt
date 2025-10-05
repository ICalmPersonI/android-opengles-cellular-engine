package com.calmperson.cellularengine.domain.scene.aabbtree

import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer

public class AABBTreeTripleBuffer : ThreadSafeTripleBuffer<AABBTree, DynamicAABBTree>() {
    override var active: AABBTree = DynamicAABBTree()
    override var pending: AABBTree = DynamicAABBTree()
    override val back: DynamicAABBTree = DynamicAABBTree()
}