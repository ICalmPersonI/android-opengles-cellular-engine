package com.calmperson.cellular_engine.rule.impl

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.node.RuleNodeView
import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTable
import com.calmperson.cellular_engine.rule.api.node.RuleNodeSpec
import com.calmperson.cellular_engine.rule.impl.RuleNode.Companion.copyNode
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal class RuleImpl : Rule {

    override val id: Uuid
    override val name: String
    override val isValid: Boolean
    override val view: RuleNodeView?
    override val nodeCount: Int
    override val cellStateColorTable: CellStateColorTable
    override val shader: String?

    val tree: RuleNode?

    override val constants: Map<String, UByte>

    @OptIn(ExperimentalUuidApi::class)
    constructor(
        id: Uuid, name: String, isValid: Boolean,
        view: RuleNodeView?, tree: RuleNode?,
        constants: Map<String, UByte>,
        cellStateColorTable: CellStateColorTable,
        shader: String?
    ) {
        this.id = id
        this.name = name
        this.tree = tree
        this.view = view
        this.isValid = isValid
        this.nodeCount = countNodes(tree)
        this.constants = constants
        this.cellStateColorTable = cellStateColorTable
        this.shader = shader
    }

    override fun preorder(): List<RuleNodeSpec?> {
        val list = mutableListOf<RuleNodeSpec?>()

        fun RuleNode?.toList() {
            if (this == null) {
                list.add(null)
                return
            }

            val spec = when (this) {
                is RuleNode.Action -> RuleNodeSpec.Action(id, op, expression, version)
                is RuleNode.Condition -> RuleNodeSpec.Condition(id, expression, version)
                is RuleNode.Set -> RuleNodeSpec.Set(id, expression, version)
            }

            list.add(spec)

            this.left.toList()
            this.right.toList()
        }

        tree.toList()

        return list
    }

    @OptIn(ExperimentalUuidApi::class)
    override fun copy(name: String?): Rule {
        val newIds = HashMap<Uuid, Uuid>()

        fun RuleNode?.generateNewIds() {
            if (this == null) return

            newIds[this.id] = Uuid.random()

            this.left.generateNewIds()
            this.right.generateNewIds()
        }

        tree.generateNewIds()

        fun RuleNode?.copyTree(): RuleNode? {
            if (this == null) return null

            val newId = newIds.getValue(this.id)
            val node = this.copyNode(id = newId)

            node.left = this.left.copyTree()
            node.right = this.right.copyTree()

            return node
        }

        fun RuleNodeView?.copyView(): RuleNodeView? {
            if (this == null) return null

            val newId = newIds.getValue(this.id)
            return this.copy(
                id = newId,
                left = this.left.copyView(),
                right = this.right.copyView()
            )
        }

        return RuleImpl(
            id = Uuid.random(),
            name = name ?: this.name,
            isValid = isValid,
            tree = tree.copyTree(),
            view = view.copyView(),
            constants = constants.toMap(),
            cellStateColorTable = cellStateColorTable.copy(),
            shader = shader
        )
    }

    private fun countNodes(node: RuleNode?): Int {
        if (node == null) return 0
        return 1 + countNodes(node.left) + countNodes(node.right)
    }

}