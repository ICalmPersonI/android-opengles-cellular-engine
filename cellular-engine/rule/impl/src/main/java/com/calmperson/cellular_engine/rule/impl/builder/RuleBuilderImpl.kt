package com.calmperson.cellular_engine.rule.impl.builder

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleBuilder
import com.calmperson.cellular_engine.rule.impl.LongIdGenerator
import com.calmperson.cellular_engine.rule.impl.RuleTreeNode
import com.calmperson.cellular_engine.rule.impl.RuleImpl

internal class RuleBuilderImpl : RuleBuilder {

    private val root: RuleTreeNode
    private var curr: RuleTreeNode

    constructor(root: RuleTreeNode) {
        this.root = root
        this.curr = root
    }

    override fun plusSelf(): RuleBuilder {
        curr.left = RuleTreeNode.PlusSelf()
        curr = curr.left!!
        return this
    }

    override fun isIn(
        args: List<UByte>,
        thenBranch: RuleBuilder,
        elseBranch: RuleBuilder,
    ): RuleBuilderImpl {
        curr.left = RuleTreeNode.IsIn(
            args = args,
            thenBranch = thenBranch.assertType().root,
            elseBranch = elseBranch.assertType().root
        )
        curr = curr.left!!
        return this
    }

    override fun equals(
        arg: UByte,
        thenBranch: RuleBuilder,
        elseBranch: RuleBuilder
    ): RuleBuilder{
        curr.left = RuleTreeNode.Equals(
            arg = arg,
            thenBranch = thenBranch.assertType().root,
            elseBranch = elseBranch.assertType().root
        )
        curr = curr.left!!
        return this
    }

    override fun shl(arg: UByte): RuleBuilder {
        curr.left = RuleTreeNode.Shl(arg = arg)
        curr = curr.left!!
        return this
    }

    override fun or(arg: UByte): RuleBuilder {
        curr.left = RuleTreeNode.Or(arg = arg)
        curr = curr.left!!
        return this
    }

    override fun and(arg: UByte): RuleBuilder {
        curr.left = RuleTreeNode.And(arg = arg)
        curr = curr.left!!
        return this
    }

    override fun build(name: String): Rule = RuleImpl(
        id = LongIdGenerator.nextId(),
        name = name,
        tree = root
    )

    private fun RuleBuilder.assertType(): RuleBuilderImpl {
        if (this !is RuleBuilderImpl) {
            throw IllegalStateException(
                "RuleBuilder instance expected to be created via RuleBuilderFactory. " +
                        "Got: ${this::class.simpleName}}"
            )
        }
        return this
    }

}