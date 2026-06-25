package com.calmperson.cellular_engine.rule.impl.assembler

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleAssembler
import com.calmperson.cellular_engine.rule.impl.RuleImpl
import com.calmperson.cellular_engine.rule.impl.RuleTreeNode
import com.calmperson.cellular_engine.rule.api.RuleNodeType
import com.calmperson.cellular_engine.rule.impl.LongIdGenerator
import com.calmperson.cellular_engine.rule.impl.RuleTreeNode.And
import com.calmperson.cellular_engine.rule.impl.RuleTreeNode.Companion.copy
import com.calmperson.cellular_engine.rule.impl.RuleTreeNode.CountNeighbors
import com.calmperson.cellular_engine.rule.impl.RuleTreeNode.Equals
import com.calmperson.cellular_engine.rule.impl.RuleTreeNode.IsIn
import com.calmperson.cellular_engine.rule.impl.RuleTreeNode.Not
import com.calmperson.cellular_engine.rule.impl.RuleTreeNode.Or
import com.calmperson.cellular_engine.rule.impl.RuleTreeNode.PlusSelf
import com.calmperson.cellular_engine.rule.impl.RuleTreeNode.Returns
import com.calmperson.cellular_engine.rule.impl.RuleTreeNode.Shl
import com.calmperson.cellular_engine.rule.impl.RuleTreeNode.Shr
import com.calmperson.cellular_engine.rule.impl.RuleTreeNode.SumNeighbors
import com.calmperson.cellular_engine.rule.impl.RuleTreeNode.WithSelf
import com.calmperson.cellular_engine.rule.impl.RuleTreeNode.Xor

internal class RuleAssemblerImpl : RuleAssembler {

    private var id: Long = LongIdGenerator.nextId()
    private var name: String = ""
    private val linkedTree = DoublyLinkedBinaryTree<RuleTreeNode>()

    override fun set(rule: Rule?) {
        if (rule !is RuleImpl) return

        id = rule.id
        name = rule.name

        linkedTree.clear()

        val list = mutableListOf<Pair<Long, RuleTreeNode>?>()

        fun helper(node: RuleTreeNode?) {
            if (node == null) {
                list.add(null)
                return
            }

            list.add(Pair(node.id, node))

            helper(node.left)
            helper(node.right)
        }

        helper(rule.detailTree)

        linkedTree.set(list)
    }

    override fun setName(name: String) {
        this.name = name
    }

    override fun setRoot(type: RuleNodeType, value: List<UByte>, attachOldRootToLeft: Boolean){
        val node = type.createNode(value)
        linkedTree.setRoot(node.id, node, attachOldRootToLeft)
    }

    override fun insertFront(targetId: Long, type: RuleNodeType, value: List<UByte>, attachExistingToLeft: Boolean) {
        val node = type.createNode(value)
        linkedTree.insertFront(targetId, node.id, node, attachExistingToLeft)
    }

    override fun insertLeft(targetId: Long, type: RuleNodeType, value: List<UByte>, shiftExistingToLeft: Boolean) {
        val node = type.createNode(value)
        linkedTree.insertLeft(targetId, node.id, node, shiftExistingToLeft)
    }

    override fun insertRight(targetId: Long, type: RuleNodeType, value: List<UByte>, shiftExistingToLeft: Boolean) {
        val node = type.createNode(value)
        linkedTree.insertRight(targetId, node.id, node, shiftExistingToLeft)
    }

    override fun replace(targetId: Long, type: RuleNodeType, value: List<UByte>, attachExistingToLeft: Boolean) {
        val new = type.createNode(value)
        val old = linkedTree.get(targetId)

        linkedTree.replace(targetId, new.id, new)
        if (new is RuleTreeNode.Condition && old is RuleTreeNode.Condition) return

        if (attachExistingToLeft) {
            linkedTree.removeRightBranch(new.id)
        } else {
            linkedTree.swapBranches(new.id)
            linkedTree.removeLeftBranch(new.id)
        }
    }

    override fun remove(targetId: Long, keepLeftSubtree: Boolean) {
        linkedTree.remove(targetId, keepLeftSubtree)
    }

    override fun swapBranches(targetId: Long) {
        val node = linkedTree.get(targetId)
        if (node !is RuleTreeNode.Condition) {
            throw IllegalStateException("Branch swapping is only allowed for condition nodes")
        }
        linkedTree.swapBranches(targetId)
    }

    override fun assemble(): Rule {
        val list = linkedTree.toList()
        val detailTree = list.iterator().assembleDetailTree()

        return RuleImpl(
            id = id,
            name = name,
            tree = detailTree
        )
    }

    private fun Iterator<RuleTreeNode?>.assembleDetailTree(): RuleTreeNode? {
        if (!hasNext()) return null
        val node = next().copy() ?: return null

        node.left = assembleDetailTree()
        node.right = assembleDetailTree()
        return node
    }

    private fun RuleNodeType.createNode(value: List<UByte>): RuleTreeNode = when (this) {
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
