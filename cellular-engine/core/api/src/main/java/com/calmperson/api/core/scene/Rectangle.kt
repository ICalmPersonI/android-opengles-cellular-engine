package com.calmperson.api.core.scene

import java.util.UUID

public interface Rectangle {
    public val id: UUID

    public val centerX: Int
    public val centerY: Int

    public val left: Int
    public val top: Int
    public val right: Int
    public val bottom: Int

    public val height: Int
    public val width: Int

    public fun update(centerX: Int, centerY: Int, left: Int, top: Int, right: Int, bottom: Int)
    public fun update(left: Int, top: Int, right: Int, bottom: Int)

    public fun fitsInside(other: Rectangle): Boolean
    public fun fitsInside(otherLeft: Int, otherTop: Int, otherRight: Int, otherBottom: Int): Boolean
    public fun contains(x: Int, y: Int): Boolean
    public fun encloses(other: Rectangle): Boolean
    public fun encloses(other: Rectangle, margin: Int): Boolean
    public fun encloses(otherLeft: Int, otherTop: Int, otherRight: Int, otherBottom: Int): Boolean
    public fun strictlyEncloses(other: Rectangle): Boolean
    public fun strictlyEncloses(otherLeft: Int, otherTop: Int, otherRight: Int, otherBottom: Int): Boolean
    public fun intersects(other: Rectangle): Boolean
    public fun intersects(otherLeft: Int, otherTop: Int, otherRight: Int, otherBottom: Int): Boolean
    public fun strictlyIntersects(other: Rectangle): Boolean
    public fun strictlyIntersects(otherLeft: Int, otherTop: Int, otherRight: Int, otherBottom: Int): Boolean
    public fun compareBounds(other: Rectangle): Boolean
    public fun compareBounds(otherLeft: Int, otherTop: Int, otherRight: Int, otherBottom: Int): Boolean
    public fun copy(): Rectangle
}