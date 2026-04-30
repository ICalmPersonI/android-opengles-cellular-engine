package com.calmperson.rule_builder_fragment

import android.graphics.Matrix
import android.graphics.PointF
import kotlin.math.exp

internal object RuleTreeUtils {

    fun RuleTreeNode.getDistanceScaling(to: RuleTreeNode): Float {
        val d = to.depth - this.depth
        val k = 0.1f
        return exp(-k * d)
    }

    fun Matrix.screenToWorld(x: Float, y: Float): PointF? {
        val pts = floatArrayOf(x, y)
        val inverse = Matrix()
        return if (invert(inverse)) {
            inverse.mapPoints(pts)
            val worldX = pts[0]
            val worldY = pts[1]
            PointF(worldX, worldY)
        } else null
    }

    fun findNodeAt(node: RuleTreeNode?, x: Float, y: Float): RuleTreeNode? {
        if (node == null) return null

        if (isPointInPolygon(x, y, node.bounds)) return node

        if (node is RuleTreeConditionNode) {
            val then = findNodeAt(node.body.thenBranch, x, y)
            if (then != null) return then
            for (branch in node.body.elseBranches) {
                val `else` = findNodeAt(branch.next, x, y)
                if (`else` != null) return `else`
            }
        }

        return findNodeAt(node.next, x, y)
    }

    /**
     * Determines if a point (x, y) is inside a polygon using the Ray Casting algorithm.
     *
     * It counts the number of times a horizontal ray starting from the point
     * intersects the polygon's edges. An odd number of intersections indicates
     * the point is inside the polygon (Jordan Curve Theorem).
     *
     * @param vertices Flat array of coordinates in [x0, y0, x1, y1, ...] format.
     * @return True if the point is contained within the polygon.
     */
    private fun isPointInPolygon(x: Float, y: Float, vertices: FloatArray): Boolean {
        var intersectCount = 0
        val count = vertices.size / 2
        for (i in 0 until count) {
            val x1 = vertices[i * 2]
            val y1 = vertices[i * 2 + 1]
            val x2 = vertices[((i + 1) % count) * 2]
            val y2 = vertices[((i + 1) % count) * 2 + 1]

            if ((y1 > y) != (y2 > y) && (x < (x2 - x1) * (y - y1) / (y2 - y1) + x1)) {
                intersectCount++
            }
        }
        return intersectCount % 2 != 0
    }

}