package com.calmperson.rule.assembler

import com.calmperson.rule.RuleNode
import com.calmperson.rule.Rule
import com.calmperson.rule.RuleNodeType
import com.calmperson.rule.And
import com.calmperson.rule.Not
import com.calmperson.rule.Or
import com.calmperson.rule.PlusSelf
import com.calmperson.rule.Returns
import com.calmperson.rule.Shl
import com.calmperson.rule.Shr
import com.calmperson.rule.Xor
import com.calmperson.rule.Equals
import com.calmperson.rule.IsIn
import com.calmperson.rule.CountNeighbors
import com.calmperson.rule.SumNeighbors
import com.calmperson.rule.WithSelf
import com.calmperson.rule.Utils
import com.calmperson.rule.Utils.assembleTree
import com.calmperson.rule.copy

class RuleAssembler {

    private val linkedTree = DoublyLinkedBinaryTree<RuleNode>()

    constructor(rule: Rule) {
        set(rule)
    }

    fun set(rule: Rule?) {
        linkedTree.clear()

        if (rule == null) return

        val list = mutableListOf<Pair<Long, RuleNode>?>()

        fun helper(node: RuleNode?) {
            if (node == null) {
                list.add(null)
                return
            }

            list.add(Pair(node.id, node))

            helper(node.left)
            helper(node.right)
        }

        helper(rule.root)

        linkedTree.set(list)
    }

    fun setRoot(type: RuleNodeType, value: List<UByte>): Boolean {
        val node = type.createNode(value)
        linkedTree.setRoot(node.id, node, true)
        return true
    }

    fun insertFront(targetId: Long, type: RuleNodeType, value: List<UByte>): Boolean {
        val node = type.createNode(value)
        linkedTree.insertFront(targetId, node.id, node, true)
        return true
    }

    fun insertLeft(targetId: Long, type: RuleNodeType, value: List<UByte>): Boolean {
        val node = type.createNode(value)
        linkedTree.insertLeft(targetId, node.id, node)
        return true
    }

    fun insertRight(targetId: Long, type: RuleNodeType, value: List<UByte>): Boolean {
        val node = type.createNode(value)
        linkedTree.insertRight(targetId, node.id, node)
        return true
    }

    fun replace(targetId: Long, type: RuleNodeType, value: List<UByte>): Boolean {
        val node = type.createNode(value)
        linkedTree.replace(targetId, node.id, node)
        return true
    }

    fun remove(targetId: Long): Boolean {
        linkedTree.remove(targetId, true)
        return true
    }

    fun assemble(name: String): Rule {
        val list = linkedTree.toList()
        return object : Rule {

            override val id: Long = System.currentTimeMillis()
            override val name: String = name
            override val root: RuleNode? = compile(list.iterator())
            override val fragmentShader: String = Utils.fragmentShaderBody.replace(
                "//rule_block", root.assembleTree()
            )
            override val nodeCount: Int = countNodes(list.iterator())

        }
    }

    private fun compile(iterator: Iterator<RuleNode?>): RuleNode? {
        if (!iterator.hasNext()) return null
        val node = iterator.next().copy() ?: return null

        node.left = compile(iterator)
        node.right = compile(iterator)

        return node
    }

    private fun countNodes(iterator: Iterator<RuleNode?>): Int {
        if (!iterator.hasNext()) return 0
        iterator.next() ?: return 0
        return 1 + countNodes(iterator) + countNodes(iterator)
    }

    private fun RuleNodeType.createNode(value: List<UByte>): RuleNode = when (this) {
        is RuleNodeType.And -> And(arg = value.first())
        is RuleNodeType.Not -> Not()
        is RuleNodeType.Or -> Or(arg = value.first())
        is RuleNodeType.PlusSelf -> PlusSelf()
        is RuleNodeType.Returns -> Returns(arg = value.first())
        is RuleNodeType.Shl -> Shl(arg = value.first())
        is RuleNodeType.Shr -> Shr(arg = value.first())
        is RuleNodeType.Xor -> Xor(arg = value.first())
        is RuleNodeType.Equals -> Equals(arg = value.first())
        is RuleNodeType.IsIn -> IsIn(args = value)
        is RuleNodeType.CountNeighbors -> CountNeighbors()
        is RuleNodeType.SumNeighbors -> SumNeighbors()
        is RuleNodeType.WithSelf -> WithSelf()
    }

}
