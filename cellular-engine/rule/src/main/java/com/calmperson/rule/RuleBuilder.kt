package com.calmperson.rule

class RuleBuilder {

    private val fragmentShaderBody = run {
        val path = "/rule_fragment.glsl"
        val resource = object {}.javaClass.getResource(path) ?: throw IllegalArgumentException("Resource not found: $path")
        resource.readText()
    }

    private val root: Node
    private var curr: Node

    private constructor(root: Node) {
        this.root = root
        this.curr = root
    }
    
    companion object {

        fun withSelf(): RuleBuilder {
            return RuleBuilder(WithSelf())
        }

        fun countNeighbors(): RuleBuilder {
            return RuleBuilder(CountNeighbors())
        }

        fun sumNeighbors(): RuleBuilder {
            return RuleBuilder(SumNeighbors())
        }

        fun returns(value: Byte): RuleBuilder {
            return RuleBuilder(Returns(value))
        }
    }

    fun plusSelf(): RuleBuilder {
        curr.next = PlusSelf()
        curr = curr.next!!
        return this
    }

    fun isIn(
        array: ByteArray,
        thenBranch: RuleBuilder,
        elseBranch: RuleBuilder?,
    ): RuleBuilder {
        curr.next = IsIn(
            arr = array,
            thenBranch = thenBranch.root,
            elseBranch = elseBranch?.root
        )
        curr = curr.next!!
        return this
    }

    fun isEquals(
        arg: Byte,
        thenBranch: RuleBuilder,
        elseBranch: RuleBuilder?
    ): RuleBuilder {
        curr.next = Equals(
            arg = arg,
            thenBranch = thenBranch.root,
            elseBranch = elseBranch?.root
        )
        curr = curr.next!!
        return this
    }

    fun shl(arg: Byte): RuleBuilder {
        curr.next = Shl(arg)
        curr = curr.next!!
        return this
    }

    fun or(arg: Byte): RuleBuilder {
        curr.next = Or(arg)
        curr = curr.next!!
        return this
    }

    fun and(arg: Byte): RuleBuilder {
        curr.next = And(arg)
        curr = curr.next!!
        return this
    }

    fun build(name: String): Rule = object : Rule {

        override val id: Long = System.currentTimeMillis()
        override val name: String = name
        override val root: Node = this@RuleBuilder.root
        override val fragmentShader: String = fragmentShaderBody.replace("//rule_block", composeNodes(root))

        private fun composeNodes(node: Node?): String {
            if (node == null) return ""
            if (node is ConditionNode) {
                val thenBranch: String = composeNodes(node.thenBranch)
                val elseBranch: String = composeNodes(node.elseBranch)
                return String.format(node.template, thenBranch, elseBranch)
            }
            return node.template + composeNodes(node.next)
        }

    }
}