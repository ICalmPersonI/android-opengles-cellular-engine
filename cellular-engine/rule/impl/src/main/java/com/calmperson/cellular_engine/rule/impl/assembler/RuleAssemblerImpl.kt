package com.calmperson.cellular_engine.rule.impl.assembler

import com.calmperson.cellular_engine.rule.api.ActionOp
import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleAssembler
import com.calmperson.cellular_engine.rule.api.RuleNodeSpec
import com.calmperson.cellular_engine.rule.api.RuleNodeType
import com.calmperson.cellular_engine.rule.impl.RuleImpl
import com.calmperson.cellular_engine.rule.impl.RuleNode
import com.calmperson.cellular_engine.rule.impl.RuleNode.*
import com.calmperson.cellular_engine.rule.impl.RuleNode.Companion.copyNode
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.iterator
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal class RuleAssemblerImpl : RuleAssembler {

    @OptIn(ExperimentalUuidApi::class)
    private var id: Uuid = Uuid.random()
    private var name: String = ""
    private val constants = mutableMapOf<String, UByte>()

    private val linkedTree = DoublyLinkedBinaryTree<Uuid, RuleNode>()

    @OptIn(ExperimentalUuidApi::class)
    override fun set(rule: Rule?) {
        if (rule == null) return
        if (rule !is RuleImpl) throw IllegalStateException()

        id = rule.id
        name = rule.name

        constants.clear()
        for ((name, value) in rule.constants) {
            constants[name] = value
        }

        linkedTree.clear()

        val list = mutableListOf<Pair<Uuid, RuleNode>?>()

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

    override fun setRoot(nodeSpec: RuleNodeSpec, attachOldRootToLeft: Boolean){
        val node = nodeSpec.createNode()
        linkedTree.setRoot(node.id, node, attachOldRootToLeft)
    }

    override fun insertFront(targetId: Uuid, nodeSpec: RuleNodeSpec, attachExistingToLeft: Boolean) {
        val node = nodeSpec.createNode()
        linkedTree.insertFront(targetId, node.id, node, attachExistingToLeft)
    }

    override fun insertLeft(targetId: Uuid, nodeSpec: RuleNodeSpec, shiftExistingToLeft: Boolean) {
        val node = nodeSpec.createNode()
        linkedTree.insertLeft(targetId, node.id, node, shiftExistingToLeft)
    }

    override fun insertRight(targetId: Uuid, nodeSpec: RuleNodeSpec, shiftExistingToLeft: Boolean) {
        val node = nodeSpec.createNode()
        linkedTree.insertRight(targetId, node.id, node, shiftExistingToLeft)
    }

    override fun replace(targetId: Uuid, nodeSpec: RuleNodeSpec, attachExistingToLeft: Boolean) {
        val new = nodeSpec.createNode()
        val old = linkedTree.get(targetId)

        linkedTree.replace(targetId, new.id, new)
        if (new is Condition && old is Condition) return

        if (attachExistingToLeft) {
            linkedTree.removeRightBranch(new.id)
        } else {
            linkedTree.swapBranches(new.id)
            linkedTree.removeLeftBranch(new.id)
        }
    }

    override fun remove(targetId: Uuid, keepLeftSubtree: Boolean) {
        linkedTree.remove(targetId, keepLeftSubtree)
    }

    override fun swapBranches(targetId: Uuid) {
        val node = linkedTree.get(targetId)
        if (node !is Condition) {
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

    override fun getNodeType(targetId: Uuid): RuleNodeType {
        val node = linkedTree.get(targetId) ?: throw IllegalStateException()
        return when (node) {
            is Initialization -> RuleNodeType.Set
            is Action -> RuleNodeType.Action
            is Condition -> RuleNodeType.Condition
        }
    }

    override fun getActionNodeOp(targetId: Uuid): ActionOp? {
        val node = linkedTree.get(targetId) ?: throw IllegalStateException()
        if (node !is Action) return null
        return node.op
    }

    override fun getNodeExpression(targetId: Uuid): String {
        val node = linkedTree.get(targetId) ?: throw IllegalStateException()
        return node.expression
    }

    override fun getConstants(): Map<String, UByte> = constants.toMap()

    override fun putConstant(name: String, value: UByte) {
        constants[name] = value
    }

    override fun removeConstant(name: String) {
        constants.remove(name)
    }

    @OptIn(ExperimentalUuidApi::class)
    override fun assemble(): Rule {
        val list = linkedTree.toList()
        val tree = list.iterator().assembleTree()

        return RuleImpl(
            id = id,
            name = name,
            tree = tree,
            constants = constants.toMap()
        )
    }


    private fun Iterator<RuleNode?>.assembleTree(): RuleNode? {
        if (!hasNext()) return null
        val node = next().copyNode() ?: return null

        node.left = assembleTree()
        node.right = assembleTree()

        return node
    }

    private fun RuleNodeSpec.createNode() = when (this) {
        is RuleNodeSpec.Initialization -> Initialization(
            expression = expression
        )
        is RuleNodeSpec.Condition -> Condition(
            expression = condition
        )
        is RuleNodeSpec.Action -> Action(
            expression = expression,
            op = op
        )
    }

}
