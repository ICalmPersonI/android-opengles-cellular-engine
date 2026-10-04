package com.calmperson.cellular_engine.rule.api.color_scheme

import com.calmperson.api.gl.color.Color

interface ColorScheme {

    operator fun get(vararg indices: Int): Color

    fun getColors(): List<Color>
    fun getAsArgb(): List<Int>
    fun getAsRgba(): List<Int>

    fun copy(): ColorScheme
}