package com.calmperson.rule.builder

import com.calmperson.rule.And
import com.calmperson.rule.CountNeighbors
import com.calmperson.rule.Equals
import com.calmperson.rule.IsIn
import com.calmperson.rule.RuleNode
import com.calmperson.rule.Or
import com.calmperson.rule.PlusSelf
import com.calmperson.rule.Returns
import com.calmperson.rule.Rule
import com.calmperson.rule.Shl
import com.calmperson.rule.SumNeighbors
import com.calmperson.rule.Utils
import com.calmperson.rule.Utils.assembleTree
import com.calmperson.rule.WithSelf

class RuleBuilder {

    private val root: RuleNode
    private var curr: RuleNode

    private constructor(root: RuleNode) {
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

        fun returns(arg: UByte): RuleBuilder {
            return RuleBuilder(Returns(arg = arg))
        }
    }

    fun plusSelf(): RuleBuilder {
        curr.left = PlusSelf()
        curr = curr.left!!
        return this
    }

    fun isIn(
        args: List<UByte>,
        thenBranch: RuleBuilder,
        elseBranch: RuleBuilder,
    ): RuleBuilder {
        curr.left = IsIn(
            args = args,
            thenBranch = thenBranch.root,
            elseBranch = elseBranch.root
        )
        curr = curr.left!!
        return this
    }

    fun isEquals(
        arg: UByte,
        thenBranch: RuleBuilder,
        elseBranch: RuleBuilder
    ): RuleBuilder {
        curr.left = Equals(
            arg = arg,
            thenBranch = thenBranch.root,
            elseBranch = elseBranch.root
        )
        curr = curr.left!!
        return this
    }

    fun shl(arg: UByte): RuleBuilder {
        curr.left = Shl(arg = arg)
        curr = curr.left!!
        return this
    }

    fun or(arg: UByte): RuleBuilder {
        curr.left = Or(arg = arg)
        curr = curr.left!!
        return this
    }

    fun and(arg: UByte): RuleBuilder {
        curr.left = And(arg = arg)
        curr = curr.left!!
        return this
    }

    fun build(name: String): Rule = object : Rule {

        override val id: Long = System.currentTimeMillis()
        override val name: String = name
        override val root: RuleNode = this@RuleBuilder.root
        override val fragmentShader: String = Utils.fragmentShaderBody.replace(
            "//rule_block", root.assembleTree()
        )
        override val nodeCount: Int = countNodes(this@RuleBuilder.root)

    }

    private fun countNodes(node: RuleNode?): Int {
        if (node == null) return 0
        return 1 + countNodes(node.left) + countNodes(node.right)
    }

}