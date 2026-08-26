package com.calmperson.rule_registry.rule_view.tree

import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeConditionNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType
import com.calmperson.rule_registry.rule_view.tree.node.group.NodeGroup
import it.unimi.dsi.fastutil.objects.Object2ObjectMap
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import it.unimi.dsi.fastutil.objects.ObjectList
import it.unimi.dsi.fastutil.objects.ObjectSet
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * @param nodes all [RuleTreeNode]
 * @param groups internalId → [NodeGroup]
 */
@OptIn(ExperimentalUuidApi::class)
internal class RuleTree(
    val nodes: ObjectList<RuleTreeNode>,
    val groups: Object2ObjectMap<Uuid, NodeGroup>,
) {

    class Iterator(val nodes: ObjectList<RuleTreeNode>) {
        private var index = 0

        fun rewind() {
            index = 0
        }

        fun hasNext(): Boolean = index < nodes.size

        fun next(): RuleTreeNode = nodes[index++]
    }

    val iterator = Iterator(nodes)

    init {
        var i = 0
        while (i < nodes.size) {
            val node = nodes[i++]
            if (node is RuleTreeConditionNode) {
                node.init(nodes)
            }
        }
    }

    fun findNodeAt(x: Float, y: Float): RuleTreeNode? {
        var i = 0
        while (i < nodes.size) {
            val node = nodes[i++]
            if (!node.isClickable || node.targetHeight == 0f || node.targetWidth == 0f) continue
            if (RuleTreeUtils.isPointInPolygon(x, y, node.points())) return node
        }
        return null
    }

    fun getNodeGroup(id: Uuid): NodeGroup = groups.getValue(id)

    fun getNodes(internalIds: ObjectSet<Uuid>, list: ObjectArrayList<RuleTreeNode>): ObjectList<RuleTreeNode> {
        val iterator = internalIds.iterator()
        while (iterator.hasNext()) {
            val id = iterator.next()
            val group = groups.getValue(id)
            list.addAll(group.nodes)
        }

        return list
    }

    fun copy(): RuleTree {
        val newNodes = ObjectArrayList<RuleTreeNode>(nodes.size)
        var i = 0
        while (i < nodes.size) {
            newNodes.add(i, nodes[i++].copy())
        }

        val newGroups = newNodes.extractGroups(groups.size)

        return RuleTree(
            nodes = newNodes,
            groups = newGroups,
        )
    }

    private fun ObjectList<RuleTreeNode>.extractGroups(expectedSize: Int): Object2ObjectMap<Uuid, NodeGroup> {
        val map = Object2ObjectOpenHashMap<Uuid, ObjectArrayList<RuleTreeNode>>(expectedSize)

        var i = 0
        while (i < size) {
            val node = this[i++]
            if (node.type is RuleTreeNodeType.EndBranch) continue

            val key = node.id
            var list = map.get(key)
            if (list == null) {
                list = ObjectArrayList<RuleTreeNode>()
                map.put(key, list)
            }

            list.add(node)
        }

        val newGroups = Object2ObjectOpenHashMap<Uuid, NodeGroup>(expectedSize)
        val iterator = map.object2ObjectEntrySet().iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()

            val key = entry.key
            val nodes = entry.value

            val cpy = groups.getValue(key).copy(nodes)

            newGroups.put(key, cpy)
        }

        return newGroups
    }

}