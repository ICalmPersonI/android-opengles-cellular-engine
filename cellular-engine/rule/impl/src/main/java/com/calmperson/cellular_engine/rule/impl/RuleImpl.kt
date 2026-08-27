package com.calmperson.cellular_engine.rule.impl

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleNodeView
import com.calmperson.cellular_engine.rule.api.RuleNodeType
import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTable
import com.calmperson.cellular_engine.rule.impl.RuleNodeValidator.validateNode
import com.calmperson.cellular_engine.rule.impl.RuleNode.Companion.copyNode
import com.calmperson.cellular_engine.rule.impl.RuleNodeValidator.isValid
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

internal class RuleImpl : Rule {

    companion object {
        private val FRAGMENT_SHADER_TEMPLATE = run {
            val path = "/rule_fragment.glsl"
            val resource = object {}.javaClass.getResource(path)
                ?: throw IllegalArgumentException("Resource not found: $path")
            resource.readText()
        }

        private const val FRAGMENT_SHADER_TEMPLATE_CONSTANTS_KEY = "//constants_block"
        private const val FRAGMENT_SHADER_TEMPLATE_BODY_KEY = "//rule_block"
    }

    @OptIn(ExperimentalUuidApi::class)
    override val id: Uuid
    override val name: String
    override val isValid: Boolean
    override val fragmentShader: String
    override val view: RuleNodeView?
    override val nodeCount: Int
    override val cellStateColorTable: CellStateColorTable

    val tree: RuleNode?

    override val constants: Map<String, UByte>

    @OptIn(ExperimentalUuidApi::class)
    constructor(id: Uuid, name: String, tree: RuleNode?, constants: Map<String, UByte>, cellStateColorTable: CellStateColorTable) {
        this.id = id
        this.name = name

        val constantsBody = constants.assembleConstants()
        val shaderWithConstants = FRAGMENT_SHADER_TEMPLATE.replace(
            FRAGMENT_SHADER_TEMPLATE_CONSTANTS_KEY, constantsBody
        )
        val shaderBody = tree.assembleShaderBody()
        this.fragmentShader = shaderWithConstants.replace(
            FRAGMENT_SHADER_TEMPLATE_BODY_KEY, shaderBody
        )

        this.tree = tree

        this.view = this.tree.toView(null)

        this.isValid = this.view.isRuleValid()

        this.nodeCount = countNodes(tree)

        this.constants = constants

        this.cellStateColorTable = cellStateColorTable
    }

    @OptIn(ExperimentalUuidApi::class)
    override fun copy(name: String?): Rule {
        fun RuleNode?.copyTree(): RuleNode? {
            if (this == null) return null

            val newId = Uuid.random()
            val node = this.copyNode(id = newId)

            node?.left = this.left.copyTree()
            node?.right = this.right.copyTree()

            return node
        }

        return RuleImpl(
            id = Uuid.random(),
            name = name ?: this.name,
            tree = tree.copyTree(),
            constants = constants.toMap(),
            cellStateColorTable = cellStateColorTable.copy()
        )
    }

    private fun RuleNode?.assembleShaderBody(): String = when (this) {
        is RuleNode.Condition -> {
            val thenBranch: String = thenBranch?.assembleShaderBody() ?: ""
            val elseBranch: String = elseBranch?.assembleShaderBody() ?: ""
            String.format(template, thenBranch, elseBranch)
        }
        is RuleNode.Action -> template + next.assembleShaderBody()
        is RuleNode.Initialization -> template + next.assembleShaderBody()
        else -> ""
    }

    private fun Map<String, UByte>.assembleConstants(): String {
        val sb = StringBuilder()
        for ((name, value) in this) {
            sb.append("uint $name = ${value}u;\n")
        }
        return sb.toString()
    }

    private fun countNodes(node: RuleNode?): Int {
        if (node == null) return 0
        return 1 + countNodes(node.left) + countNodes(node.right)
    }

    @OptIn(ExperimentalUuidApi::class)
    private fun RuleNode?.toView(parent: RuleNode?): RuleNodeView? {
        if (this == null) return null

        val currentType = when (this) {
            is RuleNode.Initialization -> RuleNodeType.Set
            is RuleNode.Action -> RuleNodeType.Action
            is RuleNode.Condition -> RuleNodeType.Condition
        }

        val parentType = when (parent) {
            is RuleNode.Initialization -> RuleNodeType.Set
            is RuleNode.Action -> RuleNodeType.Action
            is RuleNode.Condition -> RuleNodeType.Condition
            else -> null
        }

        return RuleNodeView(
            id = id,
            type = currentType,
            version = version,
            expression = expression,
            op = when (this) {
                is RuleNode.Action -> op
                else -> null
            },
            validation = validateNode(currentType, parentType),
            left = left.toView(this),
            right = right.toView(this)
        )
    }

    private fun RuleNodeView?.isRuleValid(): Boolean {
        if (this == null) return true
        if (!isValid(validation)) return false

        val left = left.isRuleValid()
        if (!left) return false

        return right.isRuleValid()
    }

}