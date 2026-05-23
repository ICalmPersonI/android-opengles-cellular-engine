package com.calmperson.rule

internal object Utils {

    val fragmentShaderBody = run {
        val path = "/rule_fragment.glsl"
        val resource = object {}.javaClass.getResource(path)
            ?: throw IllegalArgumentException("Resource not found: $path")
        resource.readText()
    }

    fun assembleTree(node: Node?): String {
        if (node == null) return ""
        if (node is Node.Condition) {
            val thenBranch: String = assembleTree(node.thenBranch)
            val elseBranch: String = assembleTree(node.elseBranch)
            return String.format(node.template, thenBranch, elseBranch)
        }
        return node.template + assembleTree(node.next)
    }

}