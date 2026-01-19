package com.calmperson.simulation.api.cell_state

import com.calmperson.api.gl.color.Color

public interface CellStateRegistry {
    public fun edit(stateId: Int, color: Color)
    public fun fillWithRandomColors()
    public fun getColors(): Array<Color>
    public fun getRawColors(): IntArray
    public fun isDirty(): Boolean
    public fun makeClean()
}