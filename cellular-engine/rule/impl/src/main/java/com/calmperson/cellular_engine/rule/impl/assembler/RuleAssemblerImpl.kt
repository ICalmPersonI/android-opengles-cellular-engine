package com.calmperson.cellular_engine.rule.impl.assembler

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleAssembler
import com.calmperson.cellular_engine.rule.impl.RuleImpl
import com.calmperson.cellular_engine.rule.impl.RuleNode
import com.calmperson.cellular_engine.rule.api.RuleNodeType
import com.calmperson.cellular_engine.rule.impl.RuleNode.And
import com.calmperson.cellular_engine.rule.impl.RuleNode.Companion.copyNode
import com.calmperson.cellular_engine.rule.impl.RuleNode.CountNeighbors
import com.calmperson.cellular_engine.rule.impl.RuleNode.Equals
import com.calmperson.cellular_engine.rule.impl.RuleNode.IsIn
import com.calmperson.cellular_engine.rule.impl.RuleNode.Not
import com.calmperson.cellular_engine.rule.impl.RuleNode.Or
import com.calmperson.cellular_engine.rule.impl.RuleNode.PlusSelf
import com.calmperson.cellular_engine.rule.impl.RuleNode.Returns
import com.calmperson.cellular_engine.rule.impl.RuleNode.Shl
import com.calmperson.cellular_engine.rule.impl.RuleNode.Shr
import com.calmperson.cellular_engine.rule.impl.RuleNode.SumNeighbors
import com.calmperson.cellular_engine.rule.impl.RuleNode.WithSelf
import com.calmperson.cellular_engine.rule.impl.RuleNode.Xor
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

internal class RuleAssemblerImpl : RuleAssembler {

    @OptIn(ExperimentalUuidApi::class)
    private var id: Uuid = Uuid.random()
    private var name: String = ""
    private val linkedTree = DoublyLinkedBinaryTree<RuleNode>()

    @OptIn(ExperimentalUuidApi::class)
    override fun set(rule: Rule?) {
        if (rule == null) return
        if (rule !is RuleImpl) throw IllegalStateException()

        id = rule.id
        name = rule.name

        linkedTree.clear()

        val list = mutableListOf<Pair<Int, RuleNode>?>()

        fun helper(node: RuleNode?) {
            if (node == null) {
                list.add(null)
                return
            }

            list.add(Pair(node.id, node))

            helper(node.left)
            helper(node.right)
        }

        helper(rule.tree)

        linkedTree.set(list)
    }

    override fun setName(name: String) {
        this.name = name
    }

    override fun setRoot(type: RuleNodeType, value: List<UByte>, attachOldRootToLeft: Boolean){
        val node = type.createNode(value)
        linkedTree.setRoot(node.id, node, attachOldRootToLeft)
    }

    override fun insertFront(targetId: Int, type: RuleNodeType, value: List<UByte>, attachExistingToLeft: Boolean) {
        val node = type.createNode(value)
        linkedTree.insertFront(targetId, node.id, node, attachExistingToLeft)
    }

    override fun insertLeft(targetId: Int, type: RuleNodeType, value: List<UByte>, shiftExistingToLeft: Boolean) {
        val node = type.createNode(value)
        linkedTree.insertLeft(targetId, node.id, node, shiftExistingToLeft)
    }

    override fun insertRight(targetId: Int, type: RuleNodeType, value: List<UByte>, shiftExistingToLeft: Boolean) {
        val node = type.createNode(value)
        linkedTree.insertRight(targetId, node.id, node, shiftExistingToLeft)
    }

    override fun replace(targetId: Int, type: RuleNodeType, value: List<UByte>, attachExistingToLeft: Boolean) {
        val new = type.createNode(value)
        val old = linkedTree.get(targetId)

        linkedTree.replace(targetId, new.id, new)
        if (new is RuleNode.Condition && old is RuleNode.Condition) return

        if (attachExistingToLeft) {
            linkedTree.removeRightBranch(new.id)
        } else {
            linkedTree.swapBranches(new.id)
            linkedTree.removeLeftBranch(new.id)
        }
    }

    override fun remove(targetId: Int, keepLeftSubtree: Boolean) {
        linkedTree.remove(targetId, keepLeftSubtree)
    }

    override fun swapBranches(targetId: Int) {
        val node = linkedTree.get(targetId)
        if (node !is RuleNode.Condition) {
            throw IllegalStateException("Branch swapping is only allowed for condition nodes")
        }
        linkedTree.swapBranches(targetId)

        fun increaseVersion(list: List<RuleNode?>) {
            val size = list.size
            var i = 0
            while (i < size) {
                val node = list[i++] ?: continue
                node.version++
            }
        }

        linkedTree.getLeft(targetId)?.let { left ->
            increaseVersion(linkedTree.toList(left.id))
        }
        linkedTree.getRight(targetId)?.let { right ->
            increaseVersion(linkedTree.toList(right.id))
        }

    }

    @OptIn(ExperimentalUuidApi::class)
    override fun assemble(): Rule {
        val list = linkedTree.toList()
        val tree = list.iterator().assembleTree()

        return RuleImpl(
            id = id,
            name = name,
            tree = tree
        )
    }


    private fun Iterator<RuleNode?>.assembleTree(): RuleNode? {
        if (!hasNext()) return null
        val node = next().copyNode() ?: return null

        node.left = assembleTree()
        node.right = assembleTree()

        return node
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
