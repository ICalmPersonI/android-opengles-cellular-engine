package com.calmperson.cellularengine.domain.scene.simulation.bounds

import com.calmperson.cellularengine.Constants
import com.calmperson.cellularengine.domain.scene.quadtree.MutableQuadtree
import com.calmperson.cellularengine.domain.scene.quadtree.Quadtree
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap

public class SimulationBoundsManager(
    private val quadtreeTripleBuffer: ThreadSafeTripleBuffer<Quadtree, MutableQuadtree>
) {

    private val boundaries = Short2ObjectOpenHashMap<MutableSimulationBounds>()

    private companion object {
        private val TAG = SimulationBoundsManager::class.simpleName

        private const val LEFT_MARGIN = 1
        private const val TOP_MARGIN = 1
        private const val RIGHT_MARGIN = 1
        private const val BOTTOM_MARGIN = 1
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
        if (quadtreeTripleBuffer.back.hasCollision(
                bounds.left, bounds.top, bounds.right, bounds.bottom,
                LEFT_MARGIN, TOP_MARGIN, RIGHT_MARGIN, BOTTOM_MARGIN
        )) {
            val resolved = quadtreeTripleBuffer.back.resolveCollision(
                bounds,
                LEFT_MARGIN, TOP_MARGIN, RIGHT_MARGIN, BOTTOM_MARGIN
            )
            quadtreeTripleBuffer.back.add(resolved)
        } else {
            quadtreeTripleBuffer.back.add(bounds)
        }
    }


    private val tempBounds = MutableSimulationBounds.of(-1, 0, 0, 0, 0)

    public fun edit(id: Short, worldX: Int, worldY: Int): Boolean {
        val bounds = boundaries.get(id)
        if (bounds == null) return false

        val centerChunkX: Int = worldX shr Constants.CHUNK_SIZE_LOG_2
        val centerChunkY: Int = worldY shr Constants.CHUNK_SIZE_LOG_2
        if ((centerChunkX != bounds.centerChunkX || centerChunkY != bounds.centerChunkY)) {
            tempBounds.edit(worldX, worldY, bounds.width, bounds.height)
            if (!quadtreeTripleBuffer.back.hasCollision(tempBounds, 0, 0, 0, 0)) {
                quadtreeTripleBuffer.back.remove(bounds)
                bounds.edit(worldX, worldY)
                quadtreeTripleBuffer.back.add(bounds)
                return true
            }
        }
        return false
    }

    public fun delete(id: Short) {
        boundaries.get(id).let { bounds ->
            boundaries.remove(id)
            quadtreeTripleBuffer.back.remove(bounds)
            quadtreeTripleBuffer.update()
        }
    }

    public fun get(id: Short): MutableSimulationBounds? {
        return boundaries.get(id)
    }

    public fun get(worldX: Int, worldY: Int): MutableSimulationBounds? {
        val chunkX: Int = worldX shr Constants.CHUNK_SIZE_LOG_2
        val chunkY: Int = worldY shr Constants.CHUNK_SIZE_LOG_2
        val list = quadtreeTripleBuffer.back.get(chunkX, chunkY)
        for (rectangle in list) {
            if (rectangle is MutableSimulationBounds) return rectangle
        }
        return null
    }

}