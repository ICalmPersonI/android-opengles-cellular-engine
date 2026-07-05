package com.calmperson.cellular_engine.rule.impl

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleNodeView
import com.calmperson.cellular_engine.rule.api.RuleNodeType
import com.calmperson.cellular_engine.rule.impl.RuleNode.Companion.copyNode
import java.util.UUID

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

    override val id: UUID
    override val name: String
    override val isValid: Boolean
    override val fragmentShader: String
    override val view: RuleNodeView?
    override val nodeCount: Int

    val detailedTree: RuleNode?
    val nodeTypeLookup: Map<Int, RuleNodeType>

    constructor(id: UUID, name: String, isValid: Boolean, view: RuleNodeView?, tree: RuleNode?) {
        this.id = id
        this.name = name
        this.isValid = isValid

        val shaderBody = tree.assembleShaderBody()
        this.fragmentShader = FRAGMENT_SHADER_TEMPLATE.replace(
            FRAGMENT_SHADER_TEMPLATE_BODY_KEY, shaderBody
        )

        this.view = view
        this.detailedTree = tree

        this.nodeCount = countNodes(tree)
        this.nodeTypeLookup = extractTypes(tree)
    }

    override fun getNodeType(nodeId: Int): RuleNodeType? = nodeTypeLookup[nodeId]

    override fun copy(name: String?): Rule {
        val newIds = hashMapOf<Int, Int>()

        fun RuleNode?.copyTree(): RuleNode? {
            if (this == null) return null

            val newId = RuleNodeIdGenerator.nextId()
            newIds[this.id] = newId

            val node = this.copyNode(id = newId)
            node?.left = this.left.copyTree()
            node?.right = this.right.copyTree()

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
            id = UUID.randomUUID(),
            name = name ?: this.name,
            isValid = this.isValid,
            tree = detailedTree.copyTree(),
            view = view.copyView()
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

    private fun extractTypes(tree: RuleNode?): HashMap<Int, RuleNodeType> {
        val map = hashMapOf<Int, RuleNodeType>()

        fun RuleNode?.helper() {
            if (this == null) return
            map[id] = type
            left?.helper()
            right?.helper()
        }

        tree.helper()
        return map
    }

    private fun countNodes(node: RuleNode?): Int {
        if (node == null) return 0
        return 1 + countNodes(node.left) + countNodes(node.right)
    }

}