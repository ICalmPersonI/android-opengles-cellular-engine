package com.calmperson.rule.builder

import com.calmperson.rule.And
import com.calmperson.rule.CountNeighbors
import com.calmperson.rule.Equals
import com.calmperson.rule.IsIn
import com.calmperson.rule.Node
import com.calmperson.rule.Or
import com.calmperson.rule.PlusSelf
import com.calmperson.rule.Returns
import com.calmperson.rule.Rule
import com.calmperson.rule.Shl
import com.calmperson.rule.SumNeighbors
import com.calmperson.rule.Utils
import com.calmperson.rule.WithSelf

class RuleBuilder {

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
        curr.left = PlusSelf()
        curr = curr.left!!
        return this
    }

    fun isIn(
        array: ByteArray,
        thenBranch: RuleBuilder,
        elseBranch: RuleBuilder,
    ): RuleBuilder {
        curr.left = IsIn(
            arr = array,
            thenBranch = thenBranch.root,
            elseBranch = elseBranch.root
        )
        curr = curr.left!!
        return this
    }

    fun isEquals(
        arg: Byte,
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

    fun shl(arg: Byte): RuleBuilder {
        curr.left = Shl(arg)
        curr = curr.left!!
        return this
    }

    fun or(arg: Byte): RuleBuilder {
        curr.left = Or(arg)
        curr = curr.left!!
        return this
    }

    fun and(arg: Byte): RuleBuilder {
        curr.left = And(arg)
        curr = curr.left!!
        return this
    }

    fun build(name: String): Rule = object : Rule {

        override val id: Long = System.currentTimeMillis()
        override val name: String = name
        override val root: Node = this@RuleBuilder.root
        override val fragmentShader: String = Utils.fragmentShaderBody.replace(
            "//rule_block", Utils.assembleTree(root)
        )

    }

}