package com.calmperson.cellular_engine.rule.api

import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTable
import com.calmperson.cellular_engine.rule.api.node.RuleNodeSpec
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

interface RuleCompiler {
    @OptIn(ExperimentalUuidApi::class)
    fun compile(
        id: Uuid,
        name: String,
        preorder: List<RuleNodeSpec?>,
        constants: Map<String, UByte>,
        cellStateColorTable: CellStateColorTable
    ): Rule
}