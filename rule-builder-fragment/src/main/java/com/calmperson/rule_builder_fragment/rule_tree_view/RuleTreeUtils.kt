package com.calmperson.rule_builder_fragment.rule_tree_view

import android.graphics.Matrix
import android.graphics.PointF
import java.util.UUID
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

        if (node is RuleTreeNodeGroup) {
            return findNodeAt(node.subTree, x, y)
        }

        if (node.width != 0f && isPointInPolygon(x, y, node.bounds)) return node

        if (node is RuleTreeConditionNodeGroup.Body.Condition) {
            val then = findNodeAt(node.thenBranch, x, y)
            if (then != null) return then
            val `else` = findNodeAt(node.elseBranch, x, y)
            if (`else` != null) return `else`
        }

        return findNodeAt(node.next, x, y)
    }

    fun findNodeById(node: RuleTreeNode?, uuid: UUID): RuleTreeNode? {
        if (node == null) return null
        if (node.id == uuid) return node
        if (node is RuleTreeNodeGroup) {
            return findNodeById(node.subTree, uuid)
        }

        if (node is RuleTreeConditionNodeGroup.Body.Condition) {
            val then = findNodeById(node.thenBranch, uuid)
            if (then != null) return then
            val `else` = findNodeById(node.elseBranch, uuid)
            if (`else` != null) return `else`
        }

        return findNodeById(node.next, uuid)
    }

    fun findAllNodesById(node: RuleTreeNode?, uuid: UUID, list: MutableList<RuleTreeNode>) {
        if (node == null) return
        if (node is RuleTreeNodeGroup) {
            findAllNodesById(node.subTree, uuid, list)
            return
        }

        if (node.id == uuid) list.add(node)


        if (node is RuleTreeConditionNodeGroup.Body.Condition) {
            findAllNodesById(node.thenBranch, uuid, list)
            findAllNodesById(node.elseBranch, uuid, list)
        }

        findAllNodesById(node.next, uuid, list)
    }

    fun findNodeGroupById(node: RuleTreeNode?, uuid: UUID): RuleTreeNodeGroup? {
        if (node == null) return null
        if (node is RuleTreeNodeGroup) {
            if (node.id == uuid) return node
            return findNodeGroupById(node.subTree, uuid)
        }

        if (node is RuleTreeConditionNodeGroup.Body.Condition) {
            val then = findNodeGroupById(node.thenBranch, uuid)
            if (then != null) return then
            val `else` = findNodeGroupById(node.elseBranch, uuid)
            if (`else` != null) return `else`
        }

        return findNodeGroupById(node.next, uuid)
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
    fun isPointInPolygon(x: Float, y: Float, vertices: FloatArray): Boolean {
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