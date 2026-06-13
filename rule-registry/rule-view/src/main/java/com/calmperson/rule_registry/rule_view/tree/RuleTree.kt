package com.calmperson.rule_registry.rule_view.tree

import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeConditionNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import it.unimi.dsi.fastutil.longs.Long2ObjectMap
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
import it.unimi.dsi.fastutil.longs.LongSet
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import it.unimi.dsi.fastutil.objects.ObjectList

internal class RuleTree(
    val nodes: ObjectList<RuleTreeNode>,
    val groups: Long2ObjectMap<ObjectList<RuleTreeNode>>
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

    fun applyStateFrom(from: RuleTree, domainIds: LongSet) {
        val iterator = domainIds.longIterator()
        while (iterator.hasNext()) {
            val id = iterator.nextLong()
            val thisGroup = groups.getValue(id)
            val fromGroup = from.groups.getValue(id)

            if (thisGroup.size != fromGroup.size) {
                throw IllegalStateException(
                    "This group size: ${thisGroup.size} From group size: ${fromGroup.size}"
                )
            }


            val size = thisGroup.size
            var i = 0
            while (i < size) {
                fromGroup[i].applyTo(thisGroup[i])
                i++
            }
        }
    }

    fun findNodeAt(x: Float, y: Float): RuleTreeNode? {
        var i = 0
        while (i < nodes.size) {
            val node = nodes[i++]
            if (!node.isVisible || !node.isClickable) continue
            if (RuleTreeUtils.isPointInPolygon(x, y, node.points())) return node
        }
        return null
    }

    fun getNodesByDomainIds(domainIds: LongSet): ObjectList<RuleTreeNode> {
        val list = ObjectArrayList<RuleTreeNode>(domainIds.size)

        val iterator = domainIds.longIterator()
        while (iterator.hasNext()) {
            val id = iterator.nextLong()
            val group = groups.get(id)
            list.addAll(group)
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
            groups = newGroups
        )
    }

    private fun ObjectList<RuleTreeNode>.extractGroups(expectedSize: Int): Long2ObjectMap<ObjectList<RuleTreeNode>> {
        val map = Long2ObjectOpenHashMap<ObjectArrayList<RuleTreeNode>>(expectedSize)

        var i = 0
        while (i < size) {
            val node = this[i++]
            val key = node.domainId
            var list = map.get(key)
            if (list == null) {
                list = ObjectArrayList<RuleTreeNode>()
                map.put(key, list)
            }

            list.add(node)
        }

        @Suppress("UNCHECKED_CAST")
        return map as Long2ObjectMap<ObjectList<RuleTreeNode>>
    }

}