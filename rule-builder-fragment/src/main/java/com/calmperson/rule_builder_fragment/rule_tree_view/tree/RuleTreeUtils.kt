package com.calmperson.rule_builder_fragment.rule_tree_view.tree

import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DomainId

internal object RuleTreeUtils {

    data class DiffResult(
        val added: Set<DomainId>,
        val removed: Set<DomainId>,
        val unchanged: Set<DomainId>
    )

    fun computeDiff(old: Set<DomainId>, new: Set<DomainId>): DiffResult = DiffResult(
        added = new - old,
        removed = old - new,
        unchanged = old.intersect(new)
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
        for (i in 0 until count) {
            val x1 = points[i * 2]
            val y1 = points[i * 2 + 1]
            val x2 = points[((i + 1) % count) * 2]
            val y2 = points[((i + 1) % count) * 2 + 1]

            if ((y1 > y) != (y2 > y) && (x < (x2 - x1) * (y - y1) / (y2 - y1) + x1)) {
                intersectCount++
            }
        }
        return intersectCount % 2 != 0
    }

}