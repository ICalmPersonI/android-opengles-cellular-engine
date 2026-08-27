package com.calmperson.cellular_engine.rule.impl.cell_state_color_table

import com.calmperson.api.gl.color.Color
import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTable
import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTableFactory

object CellStateColorTableFactoryImpl : CellStateColorTableFactory {

    override fun create(): CellStateColorTable = CellStateColorTableImpl()

    override fun create(colors: List<Int>, argb: Boolean): CellStateColorTable {
        return CellStateColorTableImpl(colors, argb)
    }

    override fun create(start: Color, end: Color): CellStateColorTable {
        return CellStateColorTableImpl(start, end)
    }

}