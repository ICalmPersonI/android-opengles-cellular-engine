package com.calmperson.cellularengine.domain.engine.line

public enum class Direction(public val x: Int, public val y: Int) {
    LEFT(-1, 0), TOP(0, 1), RIGHT(1, 0), BOTTOM(0, -1);
}
