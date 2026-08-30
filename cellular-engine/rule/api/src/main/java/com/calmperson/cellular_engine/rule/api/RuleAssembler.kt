package com.calmperson.cellular_engine.rule.api

import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTable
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
    fun setRoot(nodeSpec: RuleNodeSpec, attachOldRootToLeft: Boolean)
    fun insertFront(targetId: Uuid, nodeSpec: RuleNodeSpec, attachExistingToLeft: Boolean)
    fun insertLeft(targetId: Uuid, nodeSpec: RuleNodeSpec, shiftExistingToLeft: Boolean)
    fun insertRight(targetId: Uuid, nodeSpec: RuleNodeSpec, shiftExistingToLeft: Boolean)
    fun replace(targetId: Uuid, nodeSpec: RuleNodeSpec, attachExistingToLeft: Boolean)
    fun remove(targetId: Uuid, keepLeftSubtree: Boolean)
    fun swapBranches(targetId: Uuid)
    fun getNodeType(targetId: Uuid): RuleNodeType
    fun getNodeExpression(targetId: Uuid): String
    fun getActionNodeOp(targetId: Uuid): ActionOp?
    fun getValidationResult(targetId: Uuid): ValidationResult
    fun putConstant(name: String, value: UByte)
    fun removeConstant(name: String)
    fun assemble(): Rule

}