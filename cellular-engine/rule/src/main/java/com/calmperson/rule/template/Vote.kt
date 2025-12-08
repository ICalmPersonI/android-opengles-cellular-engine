package com.calmperson.rule.template

import com.calmperson.rule.RuleBuilder.Companion.countNeighbors
import com.calmperson.rule.RuleBuilder.Companion.returns
import com.calmperson.rule.RuleBuilder.Companion.withSelf
import com.calmperson.rule.Rule

public object Vote {

    public val rule: Rule = countNeighbors().plusSelf().isIn(
        range = intArrayOf(0, 1, 2, 3, 5),
        thenBranch = withSelf().shl(1).or(0),
        elseBranch = countNeighbors().plusSelf().isIn(
            range = intArrayOf(4, 6, 7, 8, 9),
            thenBranch = withSelf().shl(1).or(1),
            elseBranch = returns(0)
        )
    ).build()

}

