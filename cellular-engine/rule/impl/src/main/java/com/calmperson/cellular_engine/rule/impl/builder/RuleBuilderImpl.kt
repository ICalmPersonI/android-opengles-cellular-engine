package com.calmperson.cellular_engine.rule.impl.builder

import com.calmperson.cellular_engine.rule.api.ActionOp
import com.calmperson.cellular_engine.rule.api.dsl.RuleNodeValue
import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.dsl.builder.RuleBuilder
import com.calmperson.cellular_engine.rule.impl.RuleCompiler
import com.calmperson.cellular_engine.rule.impl.RuleNode
import com.calmperson.cellular_engine.rule.impl.RuleNode.*
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal class RuleBuilderImpl : RuleBuilder {

    private val root: RuleNode
    private var curr: RuleNode

    private val ruleCompiler: RuleCompiler

    constructor(
        root: Initialization,
        ruleCompiler: RuleCompiler
    ) {
        this.root = root
        this.curr = root
        this.ruleCompiler = ruleCompiler
    }

    override fun op(op: ActionOp, value: RuleNodeValue.Primitive): RuleBuilder {
        curr.left = Action(op = op, expression = value.value)
        curr = curr.left!!
        return this
    }

    override fun whenever(
        condition: RuleNodeValue.Condition,
        thenBranch: RuleBuilder.() -> RuleBuilder
    ): RuleBuilder.ConditionalBuilder {
        return ConditionalBuilderImpl(
            condition = condition,
            thenBranch = thenBranch.invoke(this)
        )
    }

    override fun doIf(
        condition: RuleNodeValue.Condition,
        thenBranch: RuleBuilder.() -> RuleBuilder
    ): RuleBuilder {
        curr.left = Condition(expression = condition.condition).apply {
            this.thenBranch = thenBranch.invoke(this@RuleBuilderImpl).assertType().root
            this.elseBranch = null
        }
        curr = curr.left!!
        return this
    }

    @OptIn(ExperimentalUuidApi::class)
    override infix fun buildWith(config: RuleBuilder.RuleConfig): Rule = ruleCompiler.compile(
        id = Uuid.random(),
        name = config.name,
        tree = root,
        constants = config.constants
            .mapKeys { e -> e.key.name }
            .mapValues { e -> e.value.literal },
        cellStateColorTable = config.cellStateColorTable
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

    inner class ConditionalBuilderImpl(
        private val condition: RuleNodeValue.Condition,
        private val thenBranch: RuleBuilder
    ) : RuleBuilder.ConditionalBuilder {

        override fun otherwise(
            branch: RuleBuilder.() -> RuleBuilder
        ): RuleBuilder {
            curr.left = Condition(expression = condition.condition).apply {
                this.thenBranch = this@ConditionalBuilderImpl.thenBranch.assertType().root
                this.elseBranch = branch.invoke(this@RuleBuilderImpl).assertType().root
            }
            curr = curr.left!!

            return this@RuleBuilderImpl
        }
    }


}