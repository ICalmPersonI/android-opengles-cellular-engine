package com.calmperson.cellularengine.domain.scene.dynamicaabbtree

import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer

public class AABBTreeTripleBuffer : ThreadSafeTripleBuffer<AABBTree, DynamicAABBTree>() {
    override var active: AABBTree = AABBTree()
    override var pending: AABBTree = AABBTree()
    override val back: DynamicAABBTree = DynamicAABBTree()
}