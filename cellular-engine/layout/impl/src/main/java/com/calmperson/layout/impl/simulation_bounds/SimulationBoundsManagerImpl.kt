package com.calmperson.layout.impl.simulation_bounds

import com.calmperson.local_storage.api.repository.LocalRepository
import com.calmperson.layout.api.SimulationBounds
import com.calmperson.layout.api.SimulationBoundsManager
import com.calmperson.layout.api.SimulationBoundsProvider
import com.calmperson.layout.dynamic_tree.api.DynamicTree
import com.calmperson.layout.dynamic_tree.api.PlacementResolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.component3
import kotlin.collections.component4

internal class SimulationBoundsManagerImpl(
    private val repository: LocalRepository<MutableSimulationBounds>,
    private val dynamicTree: DynamicTree,
    private val placementResolver: PlacementResolver,
) : SimulationBoundsManager, SimulationBoundsProvider {

    private companion object {
        private val TAG = SimulationBoundsManagerImpl::class.simpleName
    }

    private val mutex = Mutex()

    override suspend fun create(
        id: Long,
        x: Int, y: Int,
        width: Int, height: Int,
    ) = mutex.withLock {
        val bounds = MutableSimulationBounds.of(
            id,
            x, y,
            width, height
        )

        val newBounds = placementResolver.resolve(dynamicTree, bounds.minX, bounds.minY, bounds.maxX, bounds.maxY)
        if (newBounds.isEmpty()) {
            throw IllegalStateException("Unable to put simulation at {${bounds.minX}, ${bounds.minY}, ${bounds.maxX}, ${bounds.maxY}}")
        }

        val (xMin, yMin, xMax, yMax) = newBounds
        bounds.update(xMin, yMin, xMax, yMax)

        dynamicTree.insert(id, bounds.minX, bounds.minY, bounds.maxX, bounds.maxY)

        repository.put(bounds)
    }

    private val tempBounds = MutableSimulationBounds.of(-1L, -1, -1, -1, -1)

    override suspend fun move(id: Long, x: Int, y: Int, width: Int, height: Int) = mutex.withLock {
        val bounds = repository.get(id)
        if (bounds == null) return

        tempBounds.moveTo(
            x, y,
            if (width <= 0) bounds.width else width,
            if (height <= 0) bounds.height else height
        )

        if (bounds.isCongruent(tempBounds)) return
        if (dynamicTree.hasCollisionInRegion(
                id = bounds.id,
                minX = tempBounds.minX, minY = tempBounds.minY,
                maxX = tempBounds.maxX, maxY = tempBounds.maxY
        )) return

        dynamicTree.move(
            id = id,
            minX = tempBounds.minX, minY = tempBounds.minY,
            maxX = tempBounds.maxX, maxY = tempBounds.maxY
        )

        bounds.moveTo(
            x, y,
            if (width <= 0) bounds.width else width,
            if (height <= 0) bounds.height else height
        )

    }

    override suspend fun delete(id: Long): Boolean = mutex.withLock {
        repository.remove(id)
        dynamicTree.remove(id)
        return true
    }

    override suspend fun get(id: Long): SimulationBounds? = mutex.withLock {
        return repository.get(id)
    }

    override suspend fun get(x: Int, y: Int): SimulationBounds? = mutex.withLock {
        val retrieved = dynamicTree.get(x, y, x, y)
        if (retrieved.isEmpty()) return null
        val id = retrieved.first()
        return repository.get(id)
    }

    override suspend fun get(minX: Int, minY: Int, maxX: Int, maxY: Int): List<SimulationBounds> = mutex.withLock {
        val retrieved = dynamicTree.get(minX, minY, maxX, maxY)
        return retrieved.map { id -> repository.get(id) as SimulationBounds }
    }

    override suspend fun get(bounds: IntArray): List<SimulationBounds> = mutex.withLock {
        val (minX, maxX, minY, maxY) = bounds
        val retrieved = dynamicTree.get(minX, minY, maxX, maxY)
        return retrieved.map { id -> repository.get(id) as SimulationBounds }
    }

    override suspend fun save(dir: File): Unit = mutex.withLock(Dispatchers.IO)  {
        repository.save(dir)
    }

    override suspend fun load(dir: Array<File>): Unit = mutex.withLock(Dispatchers.IO) {
        repository.load(dir)
        for (bounds in repository.getAll()) {
            dynamicTree.insert(bounds.id, bounds.minX, bounds.minY, bounds.maxX, bounds.maxY)
        }
    }

    override fun dispose() {
        dynamicTree.destroy()
        placementResolver.destroy()
    }

}