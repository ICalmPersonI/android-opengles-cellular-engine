package com.calmperson.layout.impl

import com.calmperson.local_storage.api.repository.LocalRepository
import com.calmperson.layout.api.SpatialGridBounds
import com.calmperson.layout.api.SpatialGridBoundsManager
import com.calmperson.layout.api.SpatialGridBoundsProvider
import com.calmperson.layout.dynamic_tree.api.DynamicTree
import com.calmperson.layout.dynamic_tree.api.PlacementResolver
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.tinylog.kotlin.Logger
import java.io.File
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.component3
import kotlin.collections.component4

internal class SpatialGridBoundsManagerImpl(
    private val repository: LocalRepository<MutableSpatialGridBounds>,
    private val dynamicTree: DynamicTree,
    private val placementResolver: PlacementResolver,
) : SpatialGridBoundsManager, SpatialGridBoundsProvider {

    private companion object {
        private val TAG = SpatialGridBoundsManagerImpl::class.simpleName
    }

    private val mutex = Mutex()

    override suspend fun create(
        id: Long,
        x: Int, y: Int,
        width: Int, height: Int,
    ): SpatialGridBounds = mutex.withLock {
        val bounds = MutableSpatialGridBounds.of(
            id = id,
            x = x, y = y,
            width = width, height = height
        )

        val newBounds = placementResolver.resolve(dynamicTree, bounds.minX, bounds.minY, bounds.maxX, bounds.maxY)
        if (newBounds.isEmpty()) {
            throw IllegalStateException("Unable to put spatial grid bounds at {${bounds.minX}, ${bounds.minY}, ${bounds.maxX}, ${bounds.maxY}}")
        }

        val (xMin, yMin, xMax, yMax) = newBounds
        bounds.update(xMin, yMin, xMax, yMax)

        dynamicTree.insert(id, bounds.minX, bounds.minY, bounds.maxX, bounds.maxY)

        repository.put(bounds)

        return bounds
    }

    private val tempBounds = MutableSpatialGridBounds.of(-1L, -1, -1, -1, -1)

    override suspend fun move(id: Long, x: Int, y: Int, width: Int, height: Int) = mutex.withLock {
        val bounds = repository.get(id) ?: return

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

    override suspend fun get(id: Long): SpatialGridBounds? = mutex.withLock {
        return repository.get(id)
    }

    override suspend fun getAll(): List<SpatialGridBounds> {
        return repository.getAll()
    }

    override suspend fun get(x: Int, y: Int): SpatialGridBounds? = mutex.withLock {
        val retrieved = dynamicTree.get(x, y, x, y)
        if (retrieved.isEmpty()) return null
        val id = retrieved.first()
        return repository.get(id)
    }

    override suspend fun get(minX: Int, minY: Int, maxX: Int, maxY: Int): List<SpatialGridBounds> = mutex.withLock {
        val retrieved = dynamicTree.get(minX, minY, maxX, maxY)
        return retrieved.map { id -> repository.get(id) as SpatialGridBounds }
    }

    override suspend fun get(bounds: IntArray): List<SpatialGridBounds> = mutex.withLock {
        val (minX, maxX, minY, maxY) = bounds
        val retrieved = dynamicTree.get(minX, minY, maxX, maxY)
        return retrieved.map { id -> repository.get(id) as SpatialGridBounds }
    }

    override suspend fun save(id: Long, dir: File)  {
        repository.save(id, dir)
    }

    override suspend fun load(id: Long, dir: File) {
        repository.load(id, dir)

        repository.get(id)?.let { bounds ->
            mutex.withLock {
                dynamicTree.insert(bounds.id, bounds.minX, bounds.minY, bounds.maxX, bounds.maxY)
            }
        }
    }

    override fun release() {
        dynamicTree.destroy()
        Logger.info { "All instances have been released." }
    }

}