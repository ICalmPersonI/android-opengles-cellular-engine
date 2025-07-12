package com.calmperson.cellularengine.contoller

import com.calmperson.cellularengine.celldataholder.CellData

class PendingCell(
    val hash: Long,
    val data: CellData?
) {
    operator fun component1(): Long = hash
    operator fun component2(): CellData? = data
}