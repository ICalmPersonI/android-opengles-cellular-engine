package com.calmperson.core.scene.aabbtree

import com.calmperson.core.triplebuffer.ThreadSafeTripleBuffer

public class AABBTreeTripleBuffer : ThreadSafeTripleBuffer<AABBTree, DynamicAABBTree>() {
    override var active: AABBTree = DynamicAABBTree()
    override var pending: AABBTree = DynamicAABBTree()
    override val back: DynamicAABBTree = DynamicAABBTree()
}