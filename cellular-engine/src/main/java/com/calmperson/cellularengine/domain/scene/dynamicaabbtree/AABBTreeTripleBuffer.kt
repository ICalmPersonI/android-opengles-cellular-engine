package com.calmperson.cellularengine.domain.scene.dynamicaabbtree

import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer

public class AABBTreeTripleBuffer : ThreadSafeTripleBuffer<StaticAABBTree, DynamicAABBTree>() {
    override var active: StaticAABBTree = StaticAABBTree()
    override var pending: StaticAABBTree = StaticAABBTree()
    override val back: DynamicAABBTree = DynamicAABBTree()
}