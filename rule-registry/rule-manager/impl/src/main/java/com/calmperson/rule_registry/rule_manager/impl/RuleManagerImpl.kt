package com.calmperson.rule_registry.rule_manager.impl

import com.calmperson.rule.Rule
import com.calmperson.rule.builder.RuleBuilder
import com.calmperson.rule_registry.rule_manager.api.RuleManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class RuleManagerImpl : RuleManager {

    private val stateFlow: MutableStateFlow<List<Rule>> = MutableStateFlow(emptyList())

    init {
        val gameOfLife = RuleBuilder.withSelf().and(1u).isEquals(
            arg = 1u,
            thenBranch = RuleBuilder.countNeighbors().isIn(
                args = listOf(2u, 3u),
                thenBranch = RuleBuilder.returns(1u),
                elseBranch = RuleBuilder.returns(0u)
            ),
            elseBranch = RuleBuilder.withSelf().and(1u).isEquals(
                arg = 0u,
                thenBranch = RuleBuilder.countNeighbors().isEquals(
                    arg = 3u,
                    thenBranch = RuleBuilder.returns(1u),
                    elseBranch = RuleBuilder.returns(0u)
                ),
                elseBranch = RuleBuilder.returns(0u)
            )
        ).build(name = "GameOfLife")

        val vote = RuleBuilder.countNeighbors().plusSelf().isIn(
            args = listOf(0u, 1u, 2u, 3u, 5u),
            thenBranch = RuleBuilder.withSelf().shl(1u).or(0u),
            elseBranch = RuleBuilder.countNeighbors().plusSelf().isIn(
                args = listOf(4u, 6u, 7u, 8u, 9u),
                thenBranch = RuleBuilder.withSelf().shl(1u).or(1u),
                elseBranch = RuleBuilder.returns(1u)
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