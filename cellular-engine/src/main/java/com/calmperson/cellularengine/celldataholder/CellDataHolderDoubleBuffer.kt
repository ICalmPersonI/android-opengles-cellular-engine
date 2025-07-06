package com.calmperson.cellularengine.celldataholder

import com.badlogic.gdx.graphics.Color
import com.calmperson.cellularengine.doublebuffer.DoubleBuffer
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap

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

    override fun update(cells: Long2ObjectOpenHashMap<CellData?>) {
        _next.clear()
        for ((hash, data) in cells) {
            if (hash == Long.MAX_VALUE || data == null) continue
            _next.put(
                hash = hash,
                cellData = data,
                defaultValue = CellData(color = Color.SKY, generation = 0)
            )
        }
        swap()
    }

}