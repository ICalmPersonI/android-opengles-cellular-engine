package com.calmperson.layout.impl.simulation_bounds

import com.calmperson.api.local_storage.Repository
import com.calmperson.layout.api.SimulationBounds
import com.calmperson.layout.api.SimulationBoundsManager
import com.calmperson.layout.api.SimulationBoundsProvider
import com.calmperson.layout.impl.aabbtree.AABBTree
import com.calmperson.layout.impl.aabbtree.DynamicAABBTree
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.component3
import kotlin.collections.component4

public class SimulationBoundsManagerImpl(
    private val repository: Repository<MutableSimulationBounds>,
    private val aabbTreeTripleBuffer: ThreadSafeTripleBuffer<AABBTree<MutableSimulationBounds>, DynamicAABBTree<MutableSimulationBounds>>
) : SimulationBoundsManager, SimulationBoundsProvider {

    private companion object {
        private val TAG = SimulationBoundsManagerImpl::class.simpleName
    }

    public override fun create(
        id: UUID,
        x: Int, y: Int,
        width: Int, height: Int,
    ) {
        val bounds = MutableSimulationBounds.of(
            id,
            x, y,
            width, height
        )

        val aabbTree = aabbTreeTripleBuffer.back
        aabbTree.resolveCollisionAndInsert(bounds)

        runBlocking { aabbTreeTripleBuffer.update() }

        repository.put(bounds)
    }

    private val tempBounds = MutableSimulationBounds.of(UUID.randomUUID(), -1, -1, -1, -1)

    public override fun move(id: UUID, x: Int, y: Int, width: Int, height: Int) {
        val aabbTree = aabbTreeTripleBuffer.back
        val bounds = aabbTree.get(id)
        if (bounds == null) return

        tempBounds.moveTo(
            x, y,
            if (width <= 0) bounds.width else width,
            if (height <= 0) bounds.height else height
        )

        val res = aabbTree.update(
            id,
            tempBounds.left, tempBounds.top,
            tempBounds.right, tempBounds.bottom
        )
        if (res) {
            runBlocking { aabbTreeTripleBuffer.update() }
        }
    }

    public override fun delete(id: UUID): Boolean {
        repository.remove(id)
        return aabbTreeTripleBuffer.back.remove(id)
    }

    public override fun get(id: UUID): SimulationBounds? {
        return repository.get(id)
    }

    public override fun get(x: Int, y: Int): SimulationBounds? {
        val retrieved = aabbTreeTripleBuffer.back.get(x, y)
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

    public override suspend fun swapTripleBuffer() {
        aabbTreeTripleBuffer.swap()
    }

}