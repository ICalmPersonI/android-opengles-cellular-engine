package com.calmperson.cellularengine.domain.scene.simulation.bounds

import com.calmperson.cellularengine.Constants
import com.calmperson.cellularengine.domain.scene.aabbtree.DynamicAABBTree
import com.calmperson.cellularengine.domain.scene.aabbtree.AABBTree
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap

public class SimulationBoundsManager(
    private val aabbTreeTripleBuffer: ThreadSafeTripleBuffer<AABBTree, DynamicAABBTree>
) {

    private val boundaries = Short2ObjectOpenHashMap<MutableSimulationBounds>()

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
        boundaries.put(id, bounds)

        val aabbTree = aabbTreeTripleBuffer.back

        aabbTree.resolveCollisionAndInsert(bounds)
    }

    public fun move(id: Short, worldX: Int, worldY: Int): Boolean {
        val bounds = boundaries.get(id)
        if (bounds == null) return false

        val centerChunkX: Int = worldX shr Constants.CHUNK_SIZE_LOG_2
        val centerChunkY: Int = worldY shr Constants.CHUNK_SIZE_LOG_2

        val aabbTree = aabbTreeTripleBuffer.back

        if ((centerChunkX != bounds.centerChunkX || centerChunkY != bounds.centerChunkY)) {
            val oldLeft = bounds.left; val oldTop = bounds.top
            val oldRight = bounds.right; val oldBottom = bounds.bottom

            // Remove the bounds from the tree to allow efficient collision checking.
            aabbTree.remove(bounds)
            bounds.moveTo(worldX, worldY)

            if (!aabbTree.hasCollision(bounds)) {
                // Insert bounds at the new position
                aabbTree.insert(bounds)
                return true
            }

            // Rollback: restore the bounds if a collision occurs
            bounds.update(oldLeft, oldTop, oldRight, oldBottom)
            aabbTree.insert(bounds)
        }

        return false
    }

    public fun delete(id: Short): Boolean {
        val bounds = boundaries.get(id)
        if (bounds == null) return false

        boundaries.remove(id)
        if (!aabbTreeTripleBuffer.back.remove(bounds)) {
            System.err.println("Quadtree couldn't find the bounds to remove.")
            return false
        }

        return true
    }

    public fun get(id: Short): MutableSimulationBounds? {
        return boundaries.get(id)
    }

    public fun get(worldX: Int, worldY: Int): MutableSimulationBounds? {
        val chunkX: Int = worldX shr Constants.CHUNK_SIZE_LOG_2
        val chunkY: Int = worldY shr Constants.CHUNK_SIZE_LOG_2
        val retrieved = aabbTreeTripleBuffer.back.get(chunkX, chunkY)
        return retrieved as? MutableSimulationBounds
    }

}