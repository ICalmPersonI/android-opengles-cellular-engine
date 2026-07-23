package com.calmperson.cellular_engine.rule.impl.builder

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleBuilder
import com.calmperson.cellular_engine.rule.impl.RuleNode
import com.calmperson.cellular_engine.rule.impl.RuleImpl
import com.calmperson.cellular_engine.rule.impl.RuleNode.And
import com.calmperson.cellular_engine.rule.impl.RuleNode.Equals
import com.calmperson.cellular_engine.rule.impl.RuleNode.IsIn
import com.calmperson.cellular_engine.rule.impl.RuleNode.Or
import com.calmperson.cellular_engine.rule.impl.RuleNode.PlusSelf
import com.calmperson.cellular_engine.rule.impl.RuleNode.Shl
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

internal class RuleBuilderImpl : RuleBuilder {

    private val root: RuleNode
    private var curr: RuleNode

    constructor(root: RuleNode) {
        this.root = root
        this.curr = root
    }

    override fun plusSelf(): RuleBuilder {
        curr.left = PlusSelf()
        curr = curr.left!!
        return this
    }

    override fun isIn(
        args: List<UByte>,
        thenBranch: RuleBuilder,
        elseBranch: RuleBuilder,
    ): RuleBuilderImpl {
        curr.left = IsIn(args = args).apply {
            this.thenBranch = thenBranch.assertType().root
            this.elseBranch = elseBranch.assertType().root
        }
        curr = curr.left!!
        return this
    }

    override fun equals(
        arg: UByte,
        thenBranch: RuleBuilder,
        elseBranch: RuleBuilder
    ): RuleBuilder{
        curr.left = Equals(arg = arg).apply {
            this.thenBranch = thenBranch.assertType().root
            this.elseBranch = elseBranch.assertType().root
        }
        curr = curr.left!!
        return this
    }

    override fun shl(arg: UByte): RuleBuilder {
        curr.left = Shl(arg = arg)
        curr = curr.left!!
        return this
    }

    override fun or(arg: UByte): RuleBuilder {
        curr.left = Or(arg = arg)
        curr = curr.left!!
        return this
    }

    override fun and(arg: UByte): RuleBuilder {
        curr.left = And(arg = arg)
        curr = curr.left!!
        return this
    }

    @OptIn(ExperimentalUuidApi::class)
    override fun build(name: String): Rule = RuleImpl(
        id = Uuid.random(),
        name = name,
        tree = root,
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