package com.calmperson.cellularfield.field

import com.badlogic.gdx.graphics.Color
import it.unimi.dsi.fastutil.longs.LongArrayList

class CellDataHolderDoubleBuffer {

    @Volatile private var _currentHolder: CellDataHolder = CellDataHolder()
    private var _nextHolder: CellDataHolder = CellDataHolder()

    val currentGrid: CellDataHolder
        get() = _currentHolder

    fun update(cells: LongArrayList) {
        _nextHolder.clear()
        for (i in 0 until cells.size) {
            val hash = cells.getLong(i)
            _nextHolder.put(
                hash = hash,
                cellData = _currentHolder.get(hash),
                defaultValue = CellData(color = Color.SKY, generation = 0)
            )
        }
        swap()
    }

    private fun swap() {
        val temp = _currentHolder
        _currentHolder = _nextHolder
        _nextHolder = temp
    }

}