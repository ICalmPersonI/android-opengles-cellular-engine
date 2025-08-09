package com.calmperson.cellularengine.engine.grid.neighborhood

import com.calmperson.cellularengine.adapter.CoordinateAdapter.pack

public object Moore {
    public val neighborhood: Neighborhood = Neighborhood(
        1,
        listOf(
            pack(0, 0), pack(0, 1), pack(0, 2),
            pack(1, 0), pack(1, 1), pack(1, 2),
            pack(2, 0), pack(2, 1), pack(2, 2)
        )
    )
}