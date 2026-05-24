package com.calmperson.rule_builder_fragment

import androidx.lifecycle.ViewModel
import com.calmperson.rule.Node
import com.calmperson.rule.Rule
import com.calmperson.rule.assembler.RuleAssembler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class RuleBuilderFragmentViewModel @Inject constructor() : ViewModel() {


    private val ruleAssembler = RuleAssembler()

    private val _rule: MutableStateFlow<Rule?> = MutableStateFlow(null)
    val rule: StateFlow<Rule?>
        get() = _rule

    fun setRoot(node: Node) {
        ruleAssembler.setRoot(node)
        _rule.value = ruleAssembler.assemble("")
    }

    fun insertFront(targetId: UUID, node: Node) {
        ruleAssembler.insertFront(targetId, node)
        _rule.value = ruleAssembler.assemble("")
    }

    fun insertLeft(targetId: UUID, node: Node) {
        ruleAssembler.insertLeft(targetId, node)
        _rule.value = ruleAssembler.assemble("")
    }

    fun insertRight(targetId: UUID, node: Node) {
        ruleAssembler.insertRight(targetId, node)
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