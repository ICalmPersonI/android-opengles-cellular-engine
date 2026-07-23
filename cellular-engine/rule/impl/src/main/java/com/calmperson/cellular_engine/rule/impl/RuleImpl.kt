package com.calmperson.cellular_engine.rule.impl

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleNodeView
import com.calmperson.cellular_engine.rule.api.RuleNodeType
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

        private const val FRAGMENT_SHADER_TEMPLATE_BODY_KEY = "//rule_block"
    }

    @OptIn(ExperimentalUuidApi::class)
    override val id: Uuid
    override val name: String
    override val isValid: Boolean
    override val fragmentShader: String
    override val view: RuleNodeView?
    override val nodeCount: Int

    val tree: RuleNode?
    val nodeTypeLookup: Map<Int, RuleNodeType>

    @OptIn(ExperimentalUuidApi::class)
    constructor(id: Uuid, name: String, tree: RuleNode?) {
        this.id = id
        this.name = name

        val shaderBody = tree.assembleShaderBody()
        this.fragmentShader = FRAGMENT_SHADER_TEMPLATE.replace(
            FRAGMENT_SHADER_TEMPLATE_BODY_KEY, shaderBody
        )

        this.tree = tree

        this.view = this.tree.toView(null)

        this.isValid = this.view.isRuleValid()

        this.nodeCount = countNodes(tree)
        this.nodeTypeLookup = extractTypes(tree)
    }

    override fun getNodeType(nodeId: Int): RuleNodeType? = nodeTypeLookup[nodeId]

    @OptIn(ExperimentalUuidApi::class)
    override fun copy(name: String?): Rule {
        fun RuleNode?.copyTree(): RuleNode? {
            if (this == null) return null

            val newId = RuleNodeIdGenerator.nextId()
            val node = this.copyNode(id = newId)

            node?.left = this.left.copyTree()
            node?.right = this.right.copyTree()

            return node
        }

        return RuleImpl(
            id = Uuid.random(),
            name = name ?: this.name,
            tree = tree.copyTree()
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

    private fun countNodes(node: RuleNode?): Int {
        if (node == null) return 0
        return 1 + countNodes(node.left) + countNodes(node.right)
    }

    private fun RuleNode?.toView(parent: RuleNode?): RuleNodeView? {
        if (this == null) return null

        return RuleNodeView(
            id = id,
            type = nodeType,
            version = version,
            data = data,
            validation = validateNode(this.nodeType, parent?.nodeType),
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

    private fun extractTypes(tree: RuleNode?): HashMap<Int, RuleNodeType> {
        val map = hashMapOf<Int, RuleNodeType>()

        fun RuleNode?.helper() {
            if (this == null) return
            map[id] = nodeType
            left?.helper()
            right?.helper()
        }

        tree.helper()
        return map
    }

}