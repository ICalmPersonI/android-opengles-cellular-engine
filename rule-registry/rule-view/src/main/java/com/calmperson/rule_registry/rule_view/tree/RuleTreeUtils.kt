package com.calmperson.rule_registry.rule_view.tree

import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import it.unimi.dsi.fastutil.Hash
import it.unimi.dsi.fastutil.longs.LongOpenHashSet
import it.unimi.dsi.fastutil.longs.LongSet

internal object RuleTreeUtils {
    /*
    class DiffResult(
        val added: ObjectList<RuleTreeNode>,
        val removed: ObjectList<RuleTreeNode>,
        val changed: ObjectList<RuleTreeNode>,
        val unchanged: ObjectList<RuleTreeNode>
    )

     */

    class DiffResult(
        val added: LongOpenHashSet,
        val removed: LongOpenHashSet,
        val unchanged: LongOpenHashSet
    )

    private val strategy = object : Hash.Strategy<RuleTreeNode> {
        override fun hashCode(node: RuleTreeNode?): Int {
            return node?.id?.hashCode() ?: 0
        }

        override fun equals(a: RuleTreeNode?, b: RuleTreeNode?): Boolean {
            if (a === b) return true
            return a?.id == b?.id
        }
    }

    fun computeDiff(old: LongSet, new: LongSet): DiffResult = DiffResult(
        added = LongOpenHashSet(new).apply { removeAll(old) },
        removed = LongOpenHashSet(old).apply { removeAll(new) },
        unchanged = LongOpenHashSet(old).apply { retainAll(new) }
    )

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