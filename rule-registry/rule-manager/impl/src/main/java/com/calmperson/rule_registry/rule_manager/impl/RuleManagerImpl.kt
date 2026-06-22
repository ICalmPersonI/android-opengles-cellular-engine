package com.calmperson.rule_registry.rule_manager.impl

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleBuilderFactory
import com.calmperson.rule_registry.rule_manager.api.RuleManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class RuleManagerImpl(
    private val ruleBuilder: RuleBuilderFactory
) : RuleManager {

    private val stateFlow: MutableStateFlow<List<Rule>> = MutableStateFlow(emptyList())

    init {
        val gameOfLife = ruleBuilder.withSelf().and(1u).equals(
            arg = 1u,
            thenBranch = ruleBuilder.countNeighbors().isIn(
                args = listOf(2u, 3u),
                thenBranch = ruleBuilder.returns(1u),
                elseBranch = ruleBuilder.returns(0u)
            ),
            elseBranch = ruleBuilder.withSelf().and(1u).equals(
                arg = 0u,
                thenBranch = ruleBuilder.countNeighbors().equals(
                    arg = 3u,
                    thenBranch = ruleBuilder.returns(1u),
                    elseBranch = ruleBuilder.returns(0u)
                ),
                elseBranch = ruleBuilder.returns(0u)
            )
        ).build(name = "GameOfLife")

        val vote = ruleBuilder.countNeighbors().plusSelf().isIn(
            args = listOf(0u, 1u, 2u, 3u, 5u),
            thenBranch = ruleBuilder.withSelf().shl(1u).or(0u),
            elseBranch = ruleBuilder.countNeighbors().plusSelf().isIn(
                args = listOf(4u, 6u, 7u, 8u, 9u),
                thenBranch = ruleBuilder.withSelf().shl(1u).or(1u),
                elseBranch = ruleBuilder.returns(1u)
            )
        ).build(name = "Vote")


        add(gameOfLife)
        add(vote)
    }

    override fun add(rule: Rule) {
        stateFlow.value = stateFlow.value.toMutableList().also { it.add(rule) }
    }

    override fun findByName(name: String): Rule? = stateFlow.value.find { it.name == name }

    override fun get(id: Long): Rule? = stateFlow.value.find { it.id == id }

    override fun getAll(): Flow<List<Rule>> {
        return stateFlow
    }
}