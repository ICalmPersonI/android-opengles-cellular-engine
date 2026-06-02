package com.calmperson.rule_registry.rule_manager.impl

import com.calmperson.rule.Rule
import com.calmperson.rule.builder.RuleBuilder
import com.calmperson.rule_registry.rule_manager.api.RuleManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class RuleManagerImpl : RuleManager {

    private val stateFlow: MutableStateFlow<List<Rule>> = MutableStateFlow(emptyList())

    init {
        val gameOfLife = RuleBuilder.withSelf().and(1).isEquals(
            arg = 1,
            thenBranch = RuleBuilder.countNeighbors().isIn(
                array = byteArrayOf(2, 3),
                thenBranch = RuleBuilder.returns(1),
                elseBranch = RuleBuilder.returns(0)
            ),
            elseBranch = RuleBuilder.withSelf().and(1).isEquals(
                arg = 0,
                thenBranch = RuleBuilder.countNeighbors().isEquals(
                    arg = 3,
                    thenBranch = RuleBuilder.returns(1),
                    elseBranch = RuleBuilder.returns(0)
                ),
                elseBranch = RuleBuilder.returns(0)
            )
        ).build(name = "GameOfLife")

        val vote = RuleBuilder.countNeighbors().plusSelf().isIn(
            array = byteArrayOf(0, 1, 2, 3, 5),
            thenBranch = RuleBuilder.withSelf().shl(1).or(0),
            elseBranch = RuleBuilder.countNeighbors().plusSelf().isIn(
                array = byteArrayOf(4, 6, 7, 8, 9),
                thenBranch = RuleBuilder.withSelf().shl(1).or(1),
                elseBranch = RuleBuilder.returns(1)
            )
        ).build(name = "Vote")


        add(gameOfLife)
        add(vote)
    }

    override fun add(rule: Rule) {
        stateFlow.value = stateFlow.value.toMutableList().also { it.add(rule) }
    }

    override fun findByName(name: String): Rule? = stateFlow.value.find { it.name == name }

    override fun getAll(): Flow<List<Rule>> {
        return stateFlow
    }
}