package com.calmperson.cellularengine.domain.scene.simulation.bounds

import com.calmperson.cellularengine.Constants
import com.calmperson.cellularengine.Constants.CHUNK_SIZE
import com.calmperson.cellularengine.domain.scene.aabbtree.DynamicAABBTree
import com.calmperson.cellularengine.domain.scene.aabbtree.AABBTree
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer

public class SimulationBoundsManager(
    private val aabbTreeTripleBuffer: ThreadSafeTripleBuffer<AABBTree, DynamicAABBTree>
) {

    private companion object {
        private val TAG = SimulationBoundsManager::class.simpleName
    }

    public fun create(
        id: Short,
        centerWorldX: Int, centerWorldY: Int,
        width: Int, height: Int,
    ) {
        val bounds = MutableSimulationBounds.of(
            id,
            centerWorldX, centerWorldY,
            width, height
        )

        val aabbTree = aabbTreeTripleBuffer.back
        aabbTree.resolveCollisionAndInsert(bounds)
    }

    private val tempBounds = MutableSimulationBounds.of(-1, -1, -1, -1, -1)

    public fun move(id: Short, worldX: Int, worldY: Int, width: Int = -1, height: Int = -1): Boolean {
        val aabbTree = aabbTreeTripleBuffer.back
        val bounds = aabbTree.get(id, MutableSimulationBounds::class.java)
        if (bounds == null) return false

        tempBounds.moveTo(
            worldX, worldY,
            if (width <= 0) bounds.width * CHUNK_SIZE else width,
            if (height <= 0) bounds.height * CHUNK_SIZE else height
        )

        return aabbTree.update(
            id.toLong(),
            tempBounds.left, tempBounds.top,
            tempBounds.right, tempBounds.bottom
        )
    }

    public fun delete(id: Short): Boolean {
        return aabbTreeTripleBuffer.back.remove(id.toLong())
    }

    public fun get(id: Short): MutableSimulationBounds? {
        return aabbTreeTripleBuffer.back.get(id, MutableSimulationBounds::class.java)
    }

    public fun get(worldX: Int, worldY: Int): MutableSimulationBounds? {
        val chunkX: Int = worldX shr Constants.CHUNK_SIZE_LOG_2
        val chunkY: Int = worldY shr Constants.CHUNK_SIZE_LOG_2
        val retrieved = aabbTreeTripleBuffer.back.get(chunkX, chunkY, MutableSimulationBounds::class.java)
        return retrieved
    }

}