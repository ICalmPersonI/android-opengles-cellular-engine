package com.calmperson.cellular_engine.rule.assember.api

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.node.RuleNodeSpec
import com.calmperson.cellular_engine.rule.api.action_op.ActionOp
import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTable
import com.calmperson.cellular_engine.rule.api.node.RuleNodeType
import com.calmperson.cellular_engine.rule.api.node.validator.RuleNodeValidationResult
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
interface RuleAssembler {

    @OptIn(ExperimentalUuidApi::class)
    val id: Uuid
    val name: String
    val constants: Map<String, UByte>
    val cellStateColorTable: CellStateColorTable

    fun set(rule: Rule?)
    fun setName(name: String)
    fun cellStateTable(table: CellStateColorTable)
    fun setRoot(spec: RuleNodeSpec, attachOldRootToLeft: Boolean)
    fun insertFront(targetId: Uuid, spec: RuleNodeSpec, attachExistingToLeft: Boolean)
    fun insertLeft(targetId: Uuid, spec: RuleNodeSpec, shiftExistingToLeft: Boolean)
    fun insertRight(targetId: Uuid, spec: RuleNodeSpec, shiftExistingToLeft: Boolean)
    fun replace(targetId: Uuid, newSpec: RuleNodeSpec, attachExistingToLeft: Boolean)
    fun remove(targetId: Uuid, keepLeftSubtree: Boolean)
    fun swapBranches(targetId: Uuid)
    fun getNodeType(targetId: Uuid): RuleNodeType
    fun getNodeExpression(targetId: Uuid): String
    fun getActionNodeOp(targetId: Uuid): ActionOp?
    fun getValidationResult(targetId: Uuid): RuleNodeValidationResult
    fun putConstant(name: String, value: UByte)
    fun removeConstant(name: String)
    fun assemble(): Rule

}