package com.calmperson.impl.core.scene.simulation.bounds

import com.calmperson.api.core.Constants.CHUNK_SIZE_LOG2
import com.calmperson.api.local_storage.Repository
import com.calmperson.api.core.scene.SimulationBounds
import com.calmperson.api.core.scene.SimulationBoundsManager
import com.calmperson.api.core.scene.SimulationBoundsProvider
import com.calmperson.impl.core.scene.aabbtree.AABBTree
import com.calmperson.impl.core.scene.aabbtree.DynamicAABBTree
import com.calmperson.impl.core.triple_buffer.ThreadSafeTripleBuffer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.component3
import kotlin.collections.component4

public class SimulationBoundsManagerImpl(
    private val repository: Repository<SimulationBounds>,
    private val aabbTreeTripleBuffer: ThreadSafeTripleBuffer<AABBTree<MutableSimulationBounds>, DynamicAABBTree<MutableSimulationBounds>>
) : SimulationBoundsManager, SimulationBoundsProvider {

    private companion object {
        private val TAG = SimulationBoundsManagerImpl::class.simpleName
    }

    public override fun create(
        id: UUID,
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

        repository.put(bounds)
    }

    private val tempBounds = MutableSimulationBounds.of(UUID.randomUUID(), -1, -1, -1, -1)

    public override fun move(id: UUID, worldX: Int, worldY: Int, width: Int, height: Int) {
        val aabbTree = aabbTreeTripleBuffer.back
        val bounds = aabbTree.get(id)
        if (bounds == null) return

        tempBounds.moveTo(
            worldX, worldY,
            if (width <= 0) bounds.width shl CHUNK_SIZE_LOG2 else width,
            if (height <= 0) bounds.height shl CHUNK_SIZE_LOG2 else height
        )

        val res = aabbTree.update(
            id,
            tempBounds.left, tempBounds.top,
            tempBounds.right, tempBounds.bottom
        )
        if (res) {
            aabbTreeTripleBuffer.update()
        }
    }

    public override fun delete(id: UUID): Boolean {
        repository.remove(id)
        return aabbTreeTripleBuffer.back.remove(id)
    }

    public override fun get(id: UUID): SimulationBounds? {
        return repository.get(id)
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

    public override fun get(bounds: IntArray): List<SimulationBounds> {
        val (minX, maxX, minY, maxY) = bounds
        return aabbTreeTripleBuffer.getActiveBuffer().get(minX, minY, maxX, maxY)
    }

    public override suspend fun save(dir: File): Unit = withContext(Dispatchers.IO) {
        repository.save(dir)
    }

    public override suspend fun load(dir: Array<File>): Unit = withContext(Dispatchers.IO) {
        repository.load(dir)
        val back = aabbTreeTripleBuffer.back
        for (bounds in repository.getAll()) {
            back.insert(MutableSimulationBounds.of(bounds))
        }
        aabbTreeTripleBuffer.update()
    }

    public override fun swapTripleBuffer() {
        aabbTreeTripleBuffer.swap()
    }

}