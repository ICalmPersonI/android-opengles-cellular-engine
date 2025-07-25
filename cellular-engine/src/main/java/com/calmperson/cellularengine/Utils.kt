package com.calmperson.cellularengine

import com.badlogic.gdx.graphics.Color

internal object Utils {

    fun getRandomColor(): Color {
        val colorSet = arrayOf(
            Color.GRAY,
            Color.DARK_GRAY,
            Color.BLACK,
        )
        return colorSet.random()
    }

}