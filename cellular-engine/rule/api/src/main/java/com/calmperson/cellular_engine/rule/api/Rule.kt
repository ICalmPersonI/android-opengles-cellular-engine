package com.calmperson.cellular_engine.rule.api

import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTable
import com.calmperson.cellular_engine.rule.api.node.RuleNodeSpec
import com.calmperson.cellular_engine.rule.api.node.RuleNodeView
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
interface Rule {

    val id: Uuid
    val name: String
    val isValid: Boolean
    val nodeCount: Int
    val constants: Map<String, UByte>
    val view: RuleNodeView?
    val cellStateColorTable: CellStateColorTable
    val shader: String?

    fun preorder(): List<RuleNodeSpec?>
    fun copy(name: String?): Rule
}