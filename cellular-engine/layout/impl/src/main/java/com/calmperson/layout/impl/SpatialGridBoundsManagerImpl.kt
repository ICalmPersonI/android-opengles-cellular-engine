package com.calmperson.layout.impl

import com.calmperson.layout.api.SpatialGridBounds
import com.calmperson.layout.api.SpatialGridBoundsManager
import com.calmperson.layout.api.SpatialGridBoundsProvider
import com.calmperson.layout.dynamic_tree.api.DynamicTree
import com.calmperson.layout.dynamic_tree.api.PlacementResolver
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import org.tinylog.kotlin.Logger
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.component3
import kotlin.collections.component4
import kotlin.concurrent.read
import kotlin.concurrent.write

internal class SpatialGridBoundsManagerImpl(
    private val dynamicTree: DynamicTree,
    private val placementResolver: PlacementResolver,
) : SpatialGridBoundsManager, SpatialGridBoundsProvider {

    private companion object {
        private val TAG = SpatialGridBoundsManagerImpl::class.simpleName
    }

    private val lock = ReentrantReadWriteLock()

    private val cache = Long2ObjectOpenHashMap<MutableSpatialGridBounds>()

    override fun create(
        id: Long,
        x: Int, y: Int,
        width: Int, height: Int,
    ): SpatialGridBounds = lock.write {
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

        cache.put(id, bounds)

        return bounds
    }

    override fun set(id: Long, minX: Int, minY: Int, maxX: Int, maxY: Int) = lock.write {
        val bounds = MutableSpatialGridBounds.ofRawBounds(
            id, minX, minY, maxX, maxY
        )
        cache.put(id, MutableSpatialGridBounds.of(bounds))

        dynamicTree.move(
            id = id,
            minX = minX, minY = minY,
            maxX = maxX, maxY = maxY
        )
    }

    override fun move(id: Long, x: Int, y: Int, width: Int, height: Int) = lock.write {
        val bounds = cache.get(id) ?: throw IllegalStateException()

        val tempBounds = MutableSpatialGridBounds.of(-1L, -1, -1, -1, -1)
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

    override fun delete(id: Long) = lock.write {
        cache.remove(id)
        dynamicTree.remove(id)
    }

    override fun get(id: Long): SpatialGridBounds = lock.read {
        return cache.get(id) ?: throw IllegalStateException()
    }

    override fun getAll(): List<SpatialGridBounds> = lock.read {
        return cache.values.toList()
    }

    override fun get(x: Int, y: Int): SpatialGridBounds? = lock.read {
        val retrieved = dynamicTree.get(x, y, x, y)
        if (retrieved.isEmpty()) return null
        val id = retrieved.first()
        return cache.get(id)
    }

    override fun get(minX: Int, minY: Int, maxX: Int, maxY: Int): List<SpatialGridBounds> = lock.read {
        val retrieved = dynamicTree.get(minX, minY, maxX, maxY)
        return retrieved.map { id -> cache.get(id) as SpatialGridBounds }
    }



    override fun get(
        minX: Int, minY: Int, maxX: Int, maxY: Int,
        buffer: ObjectArrayList<SpatialGridBounds>
    ): Unit = lock.read {
        val retrieved = dynamicTree.get(minX, minY, maxX, maxY)
        val size = retrieved.size
        var i = 0

        while (i < size) {
            val id = retrieved[i++]
            val bounds = cache.get(id) as SpatialGridBounds
            buffer.add(bounds)
        }
    }

    override fun release() {
        cache.clear()
        dynamicTree.destroy()
        Logger.info { "All instances have been released." }
    }

}