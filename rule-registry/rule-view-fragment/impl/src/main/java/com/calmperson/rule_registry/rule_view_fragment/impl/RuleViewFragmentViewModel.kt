package com.calmperson.rule_registry.rule_view_fragment.impl

import androidx.lifecycle.ViewModel
import com.calmperson.rule.RuleNode
import com.calmperson.rule.Rule
import com.calmperson.rule.assembler.RuleAssembler
import com.calmperson.rule.builder.RuleBuilder
import com.calmperson.rule_registry.rule_manager.api.RuleManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Stack
import javax.inject.Inject

@HiltViewModel
class RuleViewFragmentViewModel @Inject constructor(
    private val ruleManager: RuleManager
) : ViewModel() {


    private val ruleAssembler = RuleAssembler(RuleBuilder.withSelf().build(""))

    private val _snapshots: Stack<Rule> = Stack()
    val snapshots: List<Rule>
        get() = _snapshots

    private val _rule: MutableStateFlow<Rule?> = MutableStateFlow(ruleAssembler.assemble(""))
    val rule: StateFlow<Rule?>
        get() = _rule

    private val _selectedNodeId: MutableStateFlow<Long?> = MutableStateFlow(null)
    val selectedNodeId: StateFlow<Long?>
        get() = _selectedNodeId

    fun selectNode(id: Long) {
        _selectedNodeId.value = id
    }

    fun setRule(ruleId: Long) {
        val rule = ruleManager.get(ruleId)
        ruleAssembler.set(rule)
        _rule.value = rule
        _snapshots.clear()
    }

    fun setRoot(node: RuleNode) {
        saveSnapshot()
        ruleAssembler.setRoot(node)
        _rule.value = ruleAssembler.assemble("")
    }

    fun insertFront(targetId: Long, node: RuleNode) {
        saveSnapshot()
        ruleAssembler.insertFront(targetId, node)
        _rule.value = ruleAssembler.assemble("")
    }

    fun insertLeft(targetId: Long, node: RuleNode) {
        saveSnapshot()
        ruleAssembler.insertLeft(targetId, node)
        _rule.value = ruleAssembler.assemble("")
    }

    fun insertRight(targetId: Long, node: RuleNode) {
        saveSnapshot()
        ruleAssembler.insertRight(targetId, node)
        _rule.value = ruleAssembler.assemble("")
    }

    fun replaceWith(targetId: Long, node: RuleNode) {
        saveSnapshot()
        _rule.value = ruleAssembler.assemble("")
    }

    fun remove(targetId: Long) {
        saveSnapshot()
        ruleAssembler.remove(targetId)
        _rule.value = ruleAssembler.assemble("")
    }

    fun restoreLastSnapshot() {
        if (_snapshots.isEmpty()) return

        val rule = _snapshots.pop()
        ruleAssembler.set(rule)
        _rule.value = ruleAssembler.assemble("")
    }

    private fun saveSnapshot() {
        val rule = ruleAssembler.assemble("")
        _snapshots.push(rule)
    }


}