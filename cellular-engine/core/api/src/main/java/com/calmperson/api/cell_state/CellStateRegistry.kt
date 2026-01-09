package com.calmperson.api.cell_state

import com.calmperson.api.render.Color

public interface CellStateRegistry {
    public fun edit(stateId: Int, color: Color)
    public fun fillWithRandomColors()
    public fun getColors(): Array<Color>
    public fun getRawColors(): IntArray
}