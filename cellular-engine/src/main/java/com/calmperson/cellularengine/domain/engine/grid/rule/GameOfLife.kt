package com.calmperson.cellularengine.domain.engine.grid.rule

import com.calmperson.cellularengine.Constants.DEAD_CELL
import com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE
import com.calmperson.cellularengine.domain.engine.core.UpdateBuffer


public class GameOfLife(
    updateBuffer: UpdateBuffer
) : GridRule(
    Context(
        "GameOfLife",
        "moore",
        arrayListOf(
            Context.LutEntry(DEAD_CELL, 3, DEFAULT_CELL_STATE),
            Context.LutEntry(DEFAULT_CELL_STATE, 2, DEFAULT_CELL_STATE),
            Context.LutEntry(DEFAULT_CELL_STATE, 3, DEFAULT_CELL_STATE)
        )
    ),
    updateBuffer
)



