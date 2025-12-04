package com.calmperson.api.cellstate

public interface CellStateRegistry {
    public fun edit(stateId: Int, color: Color)
    public fun fillWithRandomColors()
    public fun getColors(): Array<Color>
}