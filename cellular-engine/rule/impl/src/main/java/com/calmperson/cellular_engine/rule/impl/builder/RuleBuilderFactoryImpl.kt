package com.calmperson.cellular_engine.rule.impl.builder

import com.calmperson.cellular_engine.rule.api.RuleBuilder
import com.calmperson.cellular_engine.rule.api.RuleBuilderFactory
import com.calmperson.cellular_engine.rule.impl.RuleNode

object RuleBuilderFactoryImpl : RuleBuilderFactory {

    override fun withSelf(): RuleBuilder {
        return RuleBuilderImpl(RuleNode.WithSelf())
    }

    override fun countNeighbors(): RuleBuilder {
        return RuleBuilderImpl(RuleNode.CountNeighbors())
    }

    override fun sumNeighbors(): RuleBuilder {
        return RuleBuilderImpl(RuleNode.SumNeighbors())
    }

    override fun returns(arg: UByte): RuleBuilder {
        return RuleBuilderImpl(RuleNode.Returns(arg = arg))
    }

}