package com.calmperson.cellular_engine.rule.builder.impl

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleCompiler
import com.calmperson.cellular_engine.rule.api.node.RuleNodeSpec
import com.calmperson.cellular_engine.rule.api.action_op.ActionOp
import com.calmperson.cellular_engine.rule.builder.api.RuleBuilder
import com.calmperson.cellular_engine.rule.builder.api.RuleBuilderValue
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal class RuleBuilderImpl : RuleBuilder {

    private val root: RuleBuilderNode
    private var curr: RuleBuilderNode

    private val ruleCompiler: RuleCompiler

    constructor(
        root: RuleNodeSpec.Set,
        ruleCompiler: RuleCompiler
    ) {
        this.root = RuleBuilderNode(root)
        this.curr = this.root
        this.ruleCompiler = ruleCompiler
    }

    override fun op(op: ActionOp, value: RuleBuilderValue.Primitive): RuleBuilder {
        curr.left = RuleBuilderNode(
            spec = RuleNodeSpec.Action(id = Uuid.random(), op = op, expression = value.value)
        )
        curr = curr.left!!
        return this
    }

    override fun whenever(
        condition: RuleBuilderValue.Condition,
        thenBranch: RuleBuilder.() -> RuleBuilder
    ): RuleBuilder.ConditionalBuilder {
        return ConditionalBuilderImpl(
            condition = condition,
            thenBranch = thenBranch.invoke(this)
        )
    }

    override fun doIf(
        condition: RuleBuilderValue.Condition,
        thenBranch: RuleBuilder.() -> RuleBuilder
    ): RuleBuilder {
        curr.left = RuleBuilderNode(
            spec = RuleNodeSpec.Condition(id = Uuid.random(), expression = condition.condition)
        ).apply {
            this.left = thenBranch.invoke(this@RuleBuilderImpl).assertType().root
            this.right = null
        }
        curr = curr.left!!
        return this
    }

    @OptIn(ExperimentalUuidApi::class)
    override infix fun buildWith(config: RuleBuilder.RuleConfig): Rule = ruleCompiler.compile(
        id = Uuid.random(),
        name = config.name,
        preorder = root.toList(),
        constants = config.constants
            .mapKeys { e -> e.key.name }
            .mapValues { e -> e.value.literal },
        cellStateColorTable = config.cellStateColorTable
    )

    private fun RuleBuilderNode.toList(): List<RuleNodeSpec?> {
        val list = mutableListOf<RuleNodeSpec?>()

        fun helper(node: RuleBuilderNode?) {
            if (node == null) {
                list.add(null)
                return
            }

            list.add(node.spec)

            helper(node.left)
            helper(node.right)
        }

        helper(this)

        return list
    }

    private fun RuleBuilder.assertType(): RuleBuilderImpl {
        if (this !is RuleBuilderImpl) {
            throw IllegalStateException(
                "RuleBuilder instance expected to be created via RuleBuilderFactory. " +
                        "Got: ${this::class.simpleName}}"
            )
        }
        return this
    }

    inner class ConditionalBuilderImpl(
        private val condition: RuleBuilderValue.Condition,
        private val thenBranch: RuleBuilder
    ) : RuleBuilder.ConditionalBuilder {

        override fun otherwise(
            branch: RuleBuilder.() -> RuleBuilder
        ): RuleBuilder {
            curr.left = RuleBuilderNode(
                spec = RuleNodeSpec.Condition(id = Uuid.random(), expression = condition.condition)
            ).apply {
                this.left = this@ConditionalBuilderImpl.thenBranch.assertType().root
                this.right = branch.invoke(this@RuleBuilderImpl).assertType().root
            }
            curr = curr.left!!

            return this@RuleBuilderImpl
        }
    }


}