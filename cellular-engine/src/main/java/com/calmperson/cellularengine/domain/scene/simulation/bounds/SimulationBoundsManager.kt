package com.calmperson.cellularengine.domain.scene.simulation.bounds

import com.calmperson.cellularengine.Constants
import com.calmperson.cellularengine.domain.scene.dynamicaabbtree.DynamicAABBTree
import com.calmperson.cellularengine.domain.scene.dynamicaabbtree.AABBTree
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap

public class SimulationBoundsManager(
    private val aabbTreeTripleBuffer: ThreadSafeTripleBuffer<AABBTree, DynamicAABBTree>
) {

    private val boundaries = Short2ObjectOpenHashMap<MutableSimulationBounds>()

    private companion object {
        private val TAG = SimulationBoundsManager::class.simpleName
        private const val MARGIN = 1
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

        if (!aabbTree.insert(bounds, true)) {
            /*
            val resolved = aabbTree.resolveCollision(bounds, MARGIN)
            if (!aabbTree.insert(resolved, true)) {
                throw IllegalStateException()
            }

             */
            aabbTree.allocateSpace(bounds)
            if (!aabbTree.insert(bounds, false)) {
                throw IllegalStateException()
            }
        }
    }


    private val tempBounds = MutableSimulationBounds.of(-1, 0, 0, 0, 0)

    public fun edit(id: Short, worldX: Int, worldY: Int): Boolean {
        val bounds = boundaries.get(id)
        if (bounds == null) return false

        val centerChunkX: Int = worldX shr Constants.CHUNK_SIZE_LOG_2
        val centerChunkY: Int = worldY shr Constants.CHUNK_SIZE_LOG_2

        val aabbTree = aabbTreeTripleBuffer.back

        if ((centerChunkX != bounds.centerChunkX || centerChunkY != bounds.centerChunkY)) {
            val oldCenterChunkX = bounds.centerChunkX
            val oldCenterChunkY = bounds.centerChunkY

            bounds.edit(worldX, worldY)
            if (!aabbTree.move(bounds, true)) {
                bounds.edit(oldCenterChunkX, oldCenterChunkY)
                return false
            }
            return true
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