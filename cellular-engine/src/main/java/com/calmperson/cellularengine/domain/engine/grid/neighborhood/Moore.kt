package com.calmperson.cellularengine.domain.engine.grid.neighborhood

import com.calmperson.cellularengine.adapter.CoordinateAdapter.pack

public class Moore() : Neighborhood(
    1,
    listOf(
        pack(0, 0), pack(0, 1), pack(0, 2),
        pack(1, 0), pack(1, 1), pack(1, 2),
        pack(2, 0), pack(2, 1), pack(2, 2)
    )
) {
    public companion object {
        public const val ID: String = "moore"
    }
}