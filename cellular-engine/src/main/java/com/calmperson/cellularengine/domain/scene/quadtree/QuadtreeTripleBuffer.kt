package com.calmperson.cellularengine.domain.scene.quadtree

import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer

public class QuadtreeTripleBuffer : ThreadSafeTripleBuffer<Quadtree, MutableQuadtree>() {
    override var active: Quadtree = Quadtree()
    override var pending: Quadtree = Quadtree()
    override val back: MutableQuadtree = MutableQuadtree()
}