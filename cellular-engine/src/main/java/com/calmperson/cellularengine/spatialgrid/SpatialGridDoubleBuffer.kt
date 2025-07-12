package com.calmperson.cellularengine.spatialgrid

import com.calmperson.cellularengine.contoller.PendingCell
import com.calmperson.cellularengine.doublebuffer.DoubleBuffer
import com.calmperson.cellularengine.rule.Rule.Companion.DEAD_CELL_VALUE
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import java.util.concurrent.atomic.AtomicReference

class SpatialGridDoubleBuffer(chunkSize: Int) : DoubleBuffer<MutableSpatialGrid>() {

    override var _current = AtomicReference(MutableSpatialGrid(chunkSize))
    override var _next = MutableSpatialGrid(chunkSize)

    override fun update(hashes: LongArray) {
        _next.clear()
        for (hash in hashes) {
            if (hash == DEAD_CELL_VALUE) continue
            val x = SpatialHash.unpackX(hash)
            val y = SpatialHash.unpackY(hash)
            _next.put(x, y)
        }
        swap()
    }

    override fun update(hashes: LongArray, additional: ObjectArrayList<PendingCell>) {
        _next.clear()

        for (hash in hashes) {
            if (hash == DEAD_CELL_VALUE) continue
            val x = SpatialHash.unpackX(hash)
            val y = SpatialHash.unpackY(hash)
            _next.put(x, y)
        }

        for ((hash, data) in additional) {
            val x = SpatialHash.unpackX(hash)
            val y = SpatialHash.unpackY(hash)
            if (data == null) {
                _next.remove(x, y)
                continue
            }
            _next.put(x, y)
        }

        swap()
    }

}