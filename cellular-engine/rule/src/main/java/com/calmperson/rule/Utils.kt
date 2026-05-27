package com.calmperson.rule

internal object Utils {

    val fragmentShaderBody = run {
        val path = "/rule_fragment.glsl"
        val resource = object {}.javaClass.getResource(path)
            ?: throw IllegalArgumentException("Resource not found: $path")
        resource.readText()
    }

    fun assembleTree(node: Node?): String = when (node) {

        is Node.Condition -> {
            val thenBranch: String = assembleTree(node.thenBranch)
            val elseBranch: String = assembleTree(node.elseBranch)
            String.format(node.template, thenBranch, elseBranch)
        }

        is Node.Action -> {
            node.template + assembleTree(node.next)
        }

        else -> ""
    }

}