package com.calmperson.cellularengine.celldataholder

import com.badlogic.gdx.graphics.Color
import com.calmperson.cellularengine.doublebuffer.DoubleBuffer

class CellDataHolderDoubleBuffer : DoubleBuffer<MutableCellDataHolder>() {

    @Volatile override var _current: MutableCellDataHolder = MutableCellDataHolder()
    override var _next: MutableCellDataHolder = MutableCellDataHolder()

    override fun update(hashes: LongArray) {
        _next.clear()
        for (hash in hashes) {
            if (hash == Long.MAX_VALUE) continue
            _next.put(
                hash = hash,
                cellData = _current.get(hash),
                defaultValue = CellData(color = Color.SKY, generation = 0)
            )
        }
        swap()
    }

}