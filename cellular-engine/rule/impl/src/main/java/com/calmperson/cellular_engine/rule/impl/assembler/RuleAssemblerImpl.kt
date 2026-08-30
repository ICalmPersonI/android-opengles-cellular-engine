package com.calmperson.cellular_engine.rule.impl.assembler

import com.calmperson.cellular_engine.rule.api.ActionOp
import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleAssembler
import com.calmperson.cellular_engine.rule.api.RuleNodeSpec
import com.calmperson.cellular_engine.rule.api.RuleNodeType
import com.calmperson.cellular_engine.rule.api.ValidationResult
import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTable
import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTableFactory
import com.calmperson.cellular_engine.rule.impl.RuleCompiler
import com.calmperson.cellular_engine.rule.impl.RuleImpl
import com.calmperson.cellular_engine.rule.impl.RuleNode
import com.calmperson.cellular_engine.rule.impl.RuleNode.*
import com.calmperson.cellular_engine.rule.impl.RuleNode.Companion.copyNode
import com.calmperson.cellular_engine.rule.impl.RuleNode.Companion.type
import com.calmperson.cellular_engine.rule.impl.validator.RuleTreeValidator
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.collections.iterator
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal class RuleAssemblerImpl(
    cellStateColorTableFactory: CellStateColorTableFactory,
    private val ruleTreeValidator: RuleTreeValidator,
    private val ruleCompiler: RuleCompiler
) : RuleAssembler {

    override val id: Uuid
        get() = _id

    override val name: String
        get() = _name

    override val constants: Map<String, UByte>
        get() = _constants.toMap()

    override val cellStateColorTable: CellStateColorTable
        get() = _cellStateColorTable

    @OptIn(ExperimentalUuidApi::class)
    private var _id: Uuid = Uuid.random()
    private var _name: String = ""
    private val _constants = mutableMapOf<String, UByte>()
    private var _cellStateColorTable: CellStateColorTable = cellStateColorTableFactory.create()

    private val linkedTree = DoublyLinkedBinaryTree<Uuid, RuleNode>()

    @OptIn(ExperimentalUuidApi::class)
    override fun set(rule: Rule?) {
        if (rule == null) return
        if (rule !is RuleImpl) throw IllegalStateException()

        _id = rule.id
        _name = rule.name

        _constants.clear()
        for ((name, value) in rule.constants) {
            _constants[name] = value
        }

        _cellStateColorTable = rule.cellStateColorTable.copy()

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
        this._name = name
    }

    override fun cellStateTable(table: CellStateColorTable) {
        this._cellStateColorTable = table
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
                linkedTree.replace(node.id, node.id, node.copyNode(version = node.version + 1))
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

    override fun getNodeExpression(targetId: Uuid): String {
        val node = linkedTree.get(targetId) ?: throw IllegalStateException()
        return node.expression
    }

    override fun getActionNodeOp(targetId: Uuid): ActionOp? {
        val node = linkedTree.get(targetId) ?: throw IllegalStateException()
        if (node !is Action) return null
        return node.op
    }

    override fun getValidationResult(targetId: Uuid): ValidationResult {
        val node = linkedTree.get(targetId) ?: throw IllegalStateException()
        val parent = linkedTree.getParent(targetId)

        return ruleTreeValidator.validateNode(node.type(), parent?.type(), node.expression, constants.keys)
    }

    override fun putConstant(name: String, value: UByte) {
        _constants[name] = value
    }

    override fun removeConstant(name: String) {
        _constants.remove(name)
    }

    @OptIn(ExperimentalUuidApi::class)
    override fun assemble(): Rule = ruleCompiler.compile(
        id = _id,
        name = _name,
        tree = linkedTree.toList().iterator().assembleTree(),
        constants = _constants.toMap(),
        cellStateColorTable = _cellStateColorTable.copy()
    )

    private fun Iterator<RuleNode?>.assembleTree(): RuleNode? {
        if (!hasNext()) return null
        val node = next()?.copyNode() ?: return null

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
