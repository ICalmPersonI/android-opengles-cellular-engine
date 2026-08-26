package com.calmperson.rule_registry.rule_view.tree


import com.calmperson.rule_registry.rule_view.tree.node.group.NodeGroup
import it.unimi.dsi.fastutil.objects.Object2ObjectMap
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet
import it.unimi.dsi.fastutil.objects.ObjectSet
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

internal object RuleTreeUtils {

    @OptIn(ExperimentalUuidApi::class)
    class DiffResult(
        val added: ObjectSet<Uuid>,
        val removed: ObjectSet<Uuid>,
        val unchanged: ObjectSet<Uuid>
    )

    @OptIn(ExperimentalUuidApi::class)
    fun computeDiff(
        old: Object2ObjectMap<Uuid, NodeGroup>,
        new: Object2ObjectMap<Uuid, NodeGroup>
    ): DiffResult {
        val added = ObjectOpenHashSet<Uuid>()
        val removed = ObjectOpenHashSet<Uuid>()
        val unchanged = ObjectOpenHashSet<Uuid>()

        val oldEntriesIterator = old.object2ObjectEntrySet().iterator()
        while (oldEntriesIterator.hasNext()) {
            val entry = oldEntriesIterator.next()

            val key = entry.key
            val oldNode = entry.value
            val newNode = new[key]

            if (newNode == null) {
                removed.add(key)
            } else if (oldNode.version == newNode.version) {
                unchanged.add(key)
            } else {
                added.add(key)
            }
        }

        val newKeysIterator = new.keys.iterator()
        while (newKeysIterator.hasNext()) {
            val key = newKeysIterator.next()
            if (!old.containsKey(key)) {
                added.add(key)
            }
        }

        return DiffResult(added, removed, unchanged)
    }

    /**
     * Determines if a point (x, y) is inside a polygon using the Ray Casting algorithm.
     *
     * It counts the number of times a horizontal ray starting from the point
     * intersects the polygon's edges. An odd number of intersections indicates
     * the point is inside the polygon (Jordan Curve Theorem).
     *
     * @param points Flat array of coordinates in [x0, y0, x1, y1, ...] format.
     * @return True if the point is contained within the polygon.
     */
    fun isPointInPolygon(x: Float, y: Float, points: FloatArray): Boolean {
        var intersectCount = 0
        val count = points.size / 2
        var i = 0
        while (i < count) {
            val x1 = points[i * 2]
            val y1 = points[i * 2 + 1]
            val x2 = points[((i + 1) % count) * 2]
            val y2 = points[((i + 1) % count) * 2 + 1]

            if ((y1 > y) != (y2 > y) && (x < (x2 - x1) * (y - y1) / (y2 - y1) + x1)) {
                intersectCount++
            }

            i++
        }
        return intersectCount % 2 != 0
    }

}