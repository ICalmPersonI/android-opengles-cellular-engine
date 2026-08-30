package com.calmperson.cellular_engine.rule.impl

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleNodeView
import com.calmperson.cellular_engine.rule.api.RuleShader
import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTable
import com.calmperson.cellular_engine.rule.impl.RuleNode.Companion.copyNode
import com.calmperson.cellular_engine.rule.impl.rule_shader.RuleShaderImpl
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

internal class RuleImpl : Rule {

    @OptIn(ExperimentalUuidApi::class)
    override val id: Uuid
    override val name: String
    override val isValid: Boolean
    override val view: RuleNodeView?
    override val nodeCount: Int
    override val cellStateColorTable: CellStateColorTable
    override val shader: RuleShader?

    val tree: RuleNode?

    override val constants: Map<String, UByte>

    @OptIn(ExperimentalUuidApi::class)
    constructor(
        id: Uuid, name: String, isValid: Boolean,
        view: RuleNodeView?, tree: RuleNode?,
        constants: Map<String, UByte>,
        cellStateColorTable: CellStateColorTable,
        shader: RuleShader?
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
            shader = shader?.let { RuleShaderImpl(it.raw) }
        )
    }

    private fun countNodes(node: RuleNode?): Int {
        if (node == null) return 0
        return 1 + countNodes(node.left) + countNodes(node.right)
    }

}