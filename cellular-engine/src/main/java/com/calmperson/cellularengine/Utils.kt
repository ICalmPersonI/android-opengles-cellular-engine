package com.calmperson.cellularengine

import com.badlogic.gdx.graphics.Color

internal object Utils {

    fun Color.toRgb(): FloatArray {
        return floatArrayOf(this.r, this.g, this.b)
    }
}