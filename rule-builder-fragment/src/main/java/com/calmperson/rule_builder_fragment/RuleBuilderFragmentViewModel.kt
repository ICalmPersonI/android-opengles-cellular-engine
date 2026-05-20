package com.calmperson.rule_builder_fragment

import androidx.lifecycle.ViewModel
import com.calmperson.rule.Node
import com.calmperson.rule.Rule
import com.calmperson.rule.assembler.RuleAssembler
import com.calmperson.rule.builder.RuleBuilder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class RuleBuilderFragmentViewModel @Inject constructor() : ViewModel() {


    private val ruleAssembler = RuleAssembler()

    private val _rule: MutableStateFlow<Rule?> = MutableStateFlow(RuleBuilder.withSelf().and(1).isEquals(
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
    ).build(name = "GameOfLife"))
    val rule: StateFlow<Rule?>
        get() = _rule


    fun addBefore(targetId: UUID, node: Node) {
        ruleAssembler.addBefore(targetId, node)
        _rule.value = ruleAssembler.assemble("")
    }

    fun addAfter(targetId: UUID, node: Node) {
        ruleAssembler.addAfter(targetId, node)
        _rule.value = ruleAssembler.assemble("")
    }

    fun replaceWith(targetId: UUID, node: Node) {
        _rule.value = ruleAssembler.assemble("")
    }

    fun remove(targetId: UUID) {
        ruleAssembler.remove(targetId)
        _rule.value = ruleAssembler.assemble("")
    }


}