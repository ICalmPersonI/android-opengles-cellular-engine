package com.calmperson.cellular_engine.rule.impl.builder

import com.calmperson.cellular_engine.rule.api.RuleBuilder
import com.calmperson.cellular_engine.rule.api.RuleBuilderFactory
import com.calmperson.cellular_engine.rule.impl.RuleTreeNode

object RuleBuilderFactoryImpl : RuleBuilderFactory {

    override fun withSelf(): RuleBuilder {
        return RuleBuilderImpl(RuleTreeNode.WithSelf())
    }

    override fun countNeighbors(): RuleBuilder {
        return RuleBuilderImpl(RuleTreeNode.CountNeighbors())
    }

    override fun sumNeighbors(): RuleBuilder {
        return RuleBuilderImpl(RuleTreeNode.SumNeighbors())
    }

    override fun returns(arg: UByte): RuleBuilder {
        return RuleBuilderImpl(RuleTreeNode.Returns(arg = arg))
    }

}