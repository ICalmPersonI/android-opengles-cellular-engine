package com.calmperson.rule_registry.rule_view.tree

import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeConditionNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType
import com.calmperson.rule_registry.rule_view.tree.node.group.NodeGroup
import it.unimi.dsi.fastutil.ints.Int2LongMap
import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap
import it.unimi.dsi.fastutil.longs.Long2ObjectMap
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
import it.unimi.dsi.fastutil.longs.LongSet
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import it.unimi.dsi.fastutil.objects.ObjectList

/**
 * @param nodes all [RuleTreeNode]
 * @param groups internalId → [NodeGroup]
 * @param groupIds externalId → internalId
 */
internal class RuleTree(
    val nodes: ObjectList<RuleTreeNode>,
    val groups: Long2ObjectMap<NodeGroup>,
    val groupIds: Int2LongMap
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

    fun getNodeGroupByExternalId(externalId: Int): NodeGroup {
        val internalId = groupIds.getValue(externalId)
        return groups.getValue(internalId)
    }

    fun getNodesByInternalIds(internalIds: LongSet, list: ObjectArrayList<RuleTreeNode>): ObjectList<RuleTreeNode> {
        val iterator = internalIds.longIterator()
        while (iterator.hasNext()) {
            val id = iterator.nextLong()
            val group = groups.get(id)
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
            groupIds = Int2LongOpenHashMap(groupIds)
        )
    }

    private fun ObjectList<RuleTreeNode>.extractGroups(expectedSize: Int): Long2ObjectMap<NodeGroup> {
        val map = Long2ObjectOpenHashMap<ObjectArrayList<RuleTreeNode>>(expectedSize)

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

        val newGroups = Long2ObjectOpenHashMap<NodeGroup>(expectedSize)
        val iterator = map.long2ObjectEntrySet().iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()

            val key = entry.longKey
            val nodes = entry.value

            val cpy = groups.getValue(key).copy(nodes)

            newGroups.put(key, cpy)
        }

        return newGroups
    }

}