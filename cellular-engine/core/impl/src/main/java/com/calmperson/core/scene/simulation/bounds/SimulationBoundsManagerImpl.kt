package com.calmperson.core.scene.simulation.bounds

import com.calmperson.api.Constants.CHUNK_SIZE_LOG2
import com.calmperson.api.simulation.SimulationBounds
import com.calmperson.api.simulation.SimulationBoundsManager
import com.calmperson.api.simulation.SimulationBoundsProvider
import com.calmperson.core.scene.aabbtree.AABBTreeTripleBuffer

public class SimulationBoundsManagerImpl(
    private val aabbTreeTripleBuffer: AABBTreeTripleBuffer
) : SimulationBoundsManager, SimulationBoundsProvider {

    private companion object {
        private val TAG = SimulationBoundsManagerImpl::class.simpleName
    }

    public override fun create(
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

        aabbTreeTripleBuffer.update()
    }

    private val tempBounds = MutableSimulationBounds.of(-1, -1, -1, -1, -1)

    public override fun move(id: Short, worldX: Int, worldY: Int, width: Int, height: Int) {
        val aabbTree = aabbTreeTripleBuffer.back
        val bounds = aabbTree.get(id)
        if (bounds == null) return

        tempBounds.moveTo(
            worldX, worldY,
            if (width <= 0) bounds.getWidth() shl CHUNK_SIZE_LOG2 else width,
            if (height <= 0) bounds.getHeight() shl CHUNK_SIZE_LOG2 else height
        )

        val res = aabbTree.update(
            id.toLong(),
            tempBounds.getLeft(), tempBounds.getTop(),
            tempBounds.getRight(), tempBounds.getBottom()
        )
        if (res) {
            aabbTreeTripleBuffer.update()
        }
    }

    public override fun delete(id: Short): Boolean {
        return aabbTreeTripleBuffer.back.remove(id.toLong())
    }

    public override fun get(id: Short): SimulationBounds? {
        return aabbTreeTripleBuffer.back.get(id)
    }

    public override fun get(worldX: Int, worldY: Int): SimulationBounds? {
        val chunkX: Int = worldX shr CHUNK_SIZE_LOG2
        val chunkY: Int = worldY shr CHUNK_SIZE_LOG2
        val retrieved = aabbTreeTripleBuffer.back.get(chunkX, chunkY)
        return retrieved
    }

    public override fun get(minX: Int, minY: Int, maxX: Int, maxY: Int): List<SimulationBounds> {
        return aabbTreeTripleBuffer.getActiveBuffer().get(minX, minY, maxX, maxY)
    }

    public override fun swapTripleBuffer() {
        aabbTreeTripleBuffer.swap()
    }

}