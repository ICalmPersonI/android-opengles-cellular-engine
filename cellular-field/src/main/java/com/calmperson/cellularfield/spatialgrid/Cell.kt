package com.calmperson.cellularfield.spatialgrid

import com.badlogic.gdx.graphics.Color

data class Cell(
    val x: Int,
    val y: Int,
    val color: Color = Color.WHITE
)