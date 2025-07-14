package com.calmperson.cellularengine.celldataholder

import com.badlogic.gdx.graphics.Color
import com.calmperson.cellularengine.contoller.PendingCell
import com.calmperson.cellularengine.doublebuffer.DoubleBuffer
import com.calmperson.cellularengine.rule.Rule.Companion.DEAD_CELL_VALUE
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import java.util.concurrent.atomic.AtomicReference

class CellDataHolderDoubleBuffer : DoubleBuffer<MutableCellDataHolder>() {

    override var _current = AtomicReference(MutableCellDataHolder())
    override var _next = MutableCellDataHolder()

    override fun update(hashes: LongArray) {
        _next.clear()
        for (hash in hashes) {
            if (hash == DEAD_CELL_VALUE) continue
            _next.putRaw(
                hash = hash,
                value = _current.get().getRaw(hash),
                defaultValue = CellData(color = Color.SKY, generation = 0)
            )
        }
        swap()
    }

    override fun update(hashes: LongArray, additional: ObjectArrayList<PendingCell>) {
        _next.clear()

        for (hash in hashes) {
            if (hash == DEAD_CELL_VALUE) continue
            _next.putRaw(
                hash = hash,
                value = _current.get().getRaw(hash),
                defaultValue = CellData(color = Color.SKY, generation = 0)
            )
        }

        for ((hash, data) in additional) {
            if (data == null) {
                _next.remove(hash)
                continue
            }
            _next.put(hash, data)
        }

        swap()
    }

}