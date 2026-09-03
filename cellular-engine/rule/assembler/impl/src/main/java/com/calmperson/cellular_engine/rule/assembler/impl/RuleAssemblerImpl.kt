package com.calmperson.cellular_engine.rule.assembler.impl

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleCompiler
import com.calmperson.cellular_engine.rule.api.node.RuleNodeSpec
import com.calmperson.cellular_engine.rule.api.RuleNodeValidator
import com.calmperson.cellular_engine.rule.api.action_op.ActionOp
import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTable
import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTableFactory
import com.calmperson.cellular_engine.rule.api.node.RuleNodeSpec.Companion.copySpec
import com.calmperson.cellular_engine.rule.api.node.RuleNodeType
import com.calmperson.cellular_engine.rule.api.node.validator.RuleNodeValidationResult
import com.calmperson.cellular_engine.rule.assember.api.RuleAssembler
import kotlin.collections.iterator
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal class RuleAssemblerImpl(
    cellStateColorTableFactory: CellStateColorTableFactory,
    private val ruleNodeValidator: RuleNodeValidator,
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

    private val linkedTree = DoublyLinkedBinaryTree<Uuid, RuleNodeSpec>()

    @OptIn(ExperimentalUuidApi::class)
    override fun set(rule: Rule?) {
        if (rule == null) return

        _id = rule.id
        _name = rule.name

        _constants.clear()
        for ((name, value) in rule.constants) {
            _constants[name] = value
        }

        _cellStateColorTable = rule.cellStateColorTable.copy()

        linkedTree.clear()
        linkedTree.set(rule.preorder().map { spec -> spec?.let { Pair(it.id, it) } })
    }

    override fun setName(name: String) {
        this._name = name
    }

    override fun cellStateTable(table: CellStateColorTable) {
        this._cellStateColorTable = table
    }

    override fun setRoot(spec: RuleNodeSpec, attachOldRootToLeft: Boolean) {
        linkedTree.setRoot(Uuid.random(), spec, attachOldRootToLeft)
    }

    override fun insertFront(targetId: Uuid, spec: RuleNodeSpec, attachExistingToLeft: Boolean) {
        linkedTree.insertFront(targetId, Uuid.random(), spec, attachExistingToLeft)
    }

    override fun insertLeft(targetId: Uuid, spec: RuleNodeSpec, shiftExistingToLeft: Boolean) {
        linkedTree.insertLeft(targetId, Uuid.random(), spec, shiftExistingToLeft)
    }

    override fun insertRight(targetId: Uuid, spec: RuleNodeSpec, shiftExistingToLeft: Boolean) {
        linkedTree.insertRight(targetId, Uuid.random(), spec, shiftExistingToLeft)
    }

    override fun replace(targetId: Uuid, newSpec: RuleNodeSpec, attachExistingToLeft: Boolean) {
        val newId = Uuid.random()
        val old = linkedTree.get(targetId)?.value

        linkedTree.replace(targetId, newId, newSpec)
        if (newSpec is RuleNodeSpec.Condition && old is RuleNodeSpec.Condition) return

        if (attachExistingToLeft) {
            linkedTree.removeRightBranch(newId)
        } else {
            linkedTree.swapBranches(newId)
            linkedTree.removeLeftBranch(newId)
        }
    }

    override fun remove(targetId: Uuid, keepLeftSubtree: Boolean) {
        linkedTree.remove(targetId, keepLeftSubtree)
    }

    override fun swapBranches(targetId: Uuid) {
        val node = linkedTree.get(targetId)
        if (node?.value !is RuleNodeSpec.Condition) {
            throw IllegalStateException("Branch swapping is only allowed for condition nodes")
        }
        linkedTree.swapBranches(targetId)

        fun increaseVersion(nodes: List<DoublyLinkedBinaryTree.Node<Uuid, RuleNodeSpec>?>) {
            for (node in nodes) {
                if (node == null) continue

                val id = node.id
                val spec = node.value
                linkedTree.replace(
                    targetId = id,
                    valueId = id,
                    value = when (spec) {
                        is RuleNodeSpec.Action -> spec.copy(version = spec.version + 1)
                        is RuleNodeSpec.Condition -> spec.copy(version = spec.version + 1)
                        is RuleNodeSpec.Set -> spec.copy(version = spec.version + 1)
                    }
                )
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
        val spec = linkedTree.get(targetId)?.value ?: throw IllegalStateException()
        return spec.nodeType
    }

    override fun getNodeExpression(targetId: Uuid): String {
        val spec = linkedTree.get(targetId)?.value ?: throw IllegalStateException()
        return spec.expression
    }

    override fun getActionNodeOp(targetId: Uuid): ActionOp? {
        val spec = linkedTree.get(targetId)?.value ?: throw IllegalStateException()
        if (spec !is RuleNodeSpec.Action) return null
        return spec.op
    }

    override fun getValidationResult(targetId: Uuid): RuleNodeValidationResult {
        val node = linkedTree.get(targetId)?.value ?: throw IllegalStateException()
        val parent = linkedTree.getParent(targetId)?.value

        return ruleNodeValidator.validateNode(
            thisType = node.nodeType,
            parentType = parent?.nodeType,
            expression = node.expression,
            constants = constants.keys
        )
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
        preorder = linkedTree.toList().map { node -> node?.value?.copySpec() },
        constants = _constants.toMap(),
        cellStateColorTable = _cellStateColorTable.copy()
    )

}
