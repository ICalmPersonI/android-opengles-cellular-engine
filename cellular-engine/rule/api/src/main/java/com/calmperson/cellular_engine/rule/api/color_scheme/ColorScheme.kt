package com.calmperson.cellular_engine.rule.api.color_scheme

import com.calmperson.api.gl.color.Color

interface ColorScheme {

    fun getColors(): List<Color>
    fun getAsArgb(): List<Int>
    fun getAsRgba(): List<Int>

    fun copy(): ColorScheme
}