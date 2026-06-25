package com.calmperson.cellular_engine.rule.impl

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleNode
import com.calmperson.cellular_engine.rule.api.RuleNodeType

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

    override val id: Long
    override val name: String
    override val fragmentShader: String
    override val tree: RuleNode?
    override val nodeCount: Int

    val detailTree: RuleTreeNode?
    val nodeTypeLookup: Map<Long, RuleNodeType>

    constructor(id: Long, name: String, tree: RuleTreeNode?) {
        this.id = id
        this.name = name

        val shaderBody = tree.assembleShaderBody()
        this.fragmentShader = FRAGMENT_SHADER_TEMPLATE.replace(
            FRAGMENT_SHADER_TEMPLATE_BODY_KEY, shaderBody
        )
        this.tree = tree.toPreorderList()
        this.nodeCount = countNodes(tree)

        this.detailTree = tree
        this.nodeTypeLookup = extractTypes(tree)
    }

    override fun getNodeTypeFor(nodeId: Long): RuleNodeType = nodeTypeLookup.getValue(nodeId)

    private fun RuleTreeNode?.assembleShaderBody(): String = when (this) {
        is RuleTreeNode.Condition -> {
            val thenBranch: String = thenBranch?.assembleShaderBody() ?: ""
            val elseBranch: String = elseBranch?.assembleShaderBody() ?: ""
            String.format(template, thenBranch, elseBranch)
        }
        is RuleTreeNode.Action -> template + next.assembleShaderBody()
        is RuleTreeNode.Initialization -> template + next.assembleShaderBody()
        else -> ""
    }

    private fun extractTypes(tree: RuleTreeNode?): HashMap<Long, RuleNodeType> {
        val map = hashMapOf<Long, RuleNodeType>()

        fun RuleTreeNode?.helper() {
            if (this == null) return
            map[id] = type
            left?.helper()
            right?.helper()
        }

        tree.helper()
        return map
    }

    private fun RuleTreeNode?.toPreorderList(): RuleNode? {
        if (this == null) return null

        return RuleNode(
            id = id,
            type = type,
            data = when (this) {
                is RuleTreeNode.CountNeighbors -> ""
                is RuleTreeNode.SumNeighbors -> ""
                is RuleTreeNode.WithSelf -> ""
                is RuleTreeNode.And -> arg.toString()
                is RuleTreeNode.Not -> ""
                is RuleTreeNode.Or -> arg.toString()
                is RuleTreeNode.PlusSelf -> ""
                is RuleTreeNode.Returns -> arg.toString()
                is RuleTreeNode.Shl -> arg.toString()
                is RuleTreeNode.Shr -> arg.toString()
                is RuleTreeNode.Xor -> arg.toString()
                is RuleTreeNode.Equals -> arg.toString()
                is RuleTreeNode.IsIn -> args.joinToString()
            },
            left = left.toPreorderList(),
            right = right.toPreorderList()
        )
    }

    private fun countNodes(node: RuleTreeNode?): Int {
        if (node == null) return 0
        return 1 + countNodes(node.left) + countNodes(node.right)
    }
}