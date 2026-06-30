package com.calmperson.cellular_engine.rule.impl.assembler

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleAssembler
import com.calmperson.cellular_engine.rule.api.RuleNodeView
import com.calmperson.cellular_engine.rule.impl.RuleImpl
import com.calmperson.cellular_engine.rule.impl.RuleNode
import com.calmperson.cellular_engine.rule.api.RuleNodeType
import com.calmperson.cellular_engine.rule.api.ValidationResult
import com.calmperson.cellular_engine.rule.impl.RuleNode.And
import com.calmperson.cellular_engine.rule.impl.RuleNode.Companion.copy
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
import java.util.UUID

internal class RuleAssemblerImpl : RuleAssembler {

    private var id: UUID = UUID.randomUUID()
    private var name: String = ""
    private val linkedTree = DoublyLinkedBinaryTree<RuleNode>()

    override fun set(rule: Rule?) {
        if (rule !is RuleImpl) return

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

        helper(rule.detailedTree)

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

    override fun assemble(): Rule {
        val list = linkedTree.toList()
        val tree = list.iterator().assembleDetailedTree()
        val view = tree.toView()

        return RuleImpl(
            id = id,
            name = name,
            isValid = view.isRuleValid(),
            view = view,
            tree = tree,
        )
    }


    private fun Iterator<RuleNode?>.assembleDetailedTree(): RuleNode? {
        if (!hasNext()) return null
        val node = next().copy() ?: return null

        node.left = assembleDetailedTree()
        node.right = assembleDetailedTree()
        return node
    }

    private fun RuleNode?.toView(): RuleNodeView? {
        if (this == null) return null

        return RuleNodeView(
            id = id,
            type = type,
            version = version,
            data = when (this) {
                is CountNeighbors -> ""
                is SumNeighbors -> ""
                is WithSelf -> ""
                is And -> arg.toString()
                is Not -> ""
                is Or -> arg.toString()
                is PlusSelf -> ""
                is Returns -> arg.toString()
                is Shl -> arg.toString()
                is Shr -> arg.toString()
                is Xor -> arg.toString()
                is Equals -> arg.toString()
                is IsIn -> args.joinToString()
            },
            validation = validateNode(),
            left = left.toView(),
            right = right.toView()
        )
    }

    private fun RuleNode.validateNode(): ValidationResult {
        val parentType = linkedTree.getParent(this.id)?.type

        val expectedTypes = when (parentType) {
            is RuleNodeType.Initialization -> listOf(
                RuleNodeType.Action::class,
                RuleNodeType.Condition::class
            )

            is RuleNodeType.Action -> listOf(
                RuleNodeType.Action::class,
                RuleNodeType.Condition::class
            )

            is RuleNodeType.Condition -> listOf(
                RuleNodeType.Initialization::class,
                RuleNodeType.Condition::class,
                RuleNodeType.Action::class
            )

            null -> listOf(
                RuleNodeType.Initialization::class
            )
        }

        var i = 0
        while (i < expectedTypes.size) {
            val type = expectedTypes[i++]
            if (type.isInstance(this.type)) {
                return ValidationResult.Ok()
            }
        }

        return ValidationResult.Error(expectedTypes)
    }

    private fun RuleNodeView?.isRuleValid(): Boolean {
        if (this == null) return true
        if (validation is ValidationResult.Error) return false

        val left = left.isRuleValid()
        if (!left) return false

        return right.isRuleValid()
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
