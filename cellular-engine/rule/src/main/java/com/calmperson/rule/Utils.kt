package com.calmperson.rule

internal object Utils {

    val fragmentShaderBody = run {
        val path = "/rule_fragment.glsl"
        val resource = object {}.javaClass.getResource(path)
            ?: throw IllegalArgumentException("Resource not found: $path")
        resource.readText()
    }

    fun Node?.assembleTree(): String = when (this) {

        is Node.Condition -> {
            val thenBranch: String = thenBranch?.assembleTree() ?: ""
            val elseBranch: String = elseBranch?.assembleTree() ?: ""
            String.format(template, thenBranch, elseBranch)
        }

        is Node.Action -> template + next.assembleTree()

        else -> ""
    }

}