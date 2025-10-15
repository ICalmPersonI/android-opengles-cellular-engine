package com.calmperson.cellularengine.domain.cellstate

import com.badlogic.gdx.graphics.Color

public class CellState(
    public val id: Byte,
    public val color: Color
) {
    public fun copy(): CellState {
        return CellState(id, color)
    }
}