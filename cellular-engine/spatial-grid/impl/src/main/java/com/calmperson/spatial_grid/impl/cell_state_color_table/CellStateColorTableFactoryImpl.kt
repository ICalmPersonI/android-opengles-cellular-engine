package com.calmperson.spatial_grid.impl.cell_state_color_table

import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTableFactory

object CellStateColorTableFactoryImpl : CellStateColorTableFactory {

    override fun create(): CellStateColorTable = CellStateColorTableImpl()

    override fun create(colors: IntArray): CellStateColorTable {
        return CellStateColorTableImpl(colors)
    }

    override fun create(start: Int, end: Int): CellStateColorTable {
        return CellStateColorTableImpl(start, end)
    }

}