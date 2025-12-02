package com.calmperson.core.shape

import com.calmperson.api.Rectangle

public abstract class Box : Rectangle {

    public companion object {

        private class BoxImpl(
            left: Int, top: Int, right: Int, bottom: Int
        ) : Box(left, top, right, bottom) {
            override fun copy(): Box {
                return BoxImpl(getLeft(), getTop(), getRight(), getBottom())
            }
        }

        public fun of(left: Int, top: Int, right: Int, bottom: Int): Box {
            return BoxImpl(left, top, right, bottom)
        }

    }

    public val id: Long

    private var centerX: Int
    private var centerY: Int

    private var left: Int = 0
    private var top: Int = 0
    private var right: Int = 0
    private var bottom: Int = 0

    private var width: Int
    private var height: Int

    public constructor(id: Long, left: Int, top: Int, right: Int, bottom: Int) {
        this.id = id

        this.centerX = (left + right) / 2
        this.centerY = (bottom + top) / 2

        this.left = left
        this.top = top
        this.right = right
        this.bottom = bottom

        this.width = right - left + 1
        this.height = top - bottom + 1
    }

    public constructor(left: Int, top: Int, right: Int, bottom: Int) {
        this.id = -1

        this.centerX = (left + right) / 2
        this.centerY = (bottom + top) / 2

        this.left = left
        this.top = top
        this.right = right
        this.bottom = bottom

        this.width = right - left + 1
        this.height = top - bottom + 1
    }

    override fun getCenterX(): Int = centerX
    override fun getCenterY(): Int = centerY

    override fun getLeft(): Int = left
    override fun getTop(): Int = top
    override fun getRight(): Int = right
    override fun getBottom(): Int = bottom

    override fun getHeight(): Int = height
    override fun getWidth(): Int = width

    public fun update(centerX: Int, centerY: Int, left: Int, top: Int, right: Int, bottom: Int) {
        this.centerX = centerX
        this.centerY = centerY

        this.left = left
        this.top = top
        this.right = right
        this.bottom = bottom

        this.width = right - left + 1
        this.height = top - bottom + 1
    }

    public fun update(left: Int, top: Int, right: Int, bottom: Int) {
        this.centerX = (left + right) / 2
        this.centerY = (bottom + top) / 2

        this.left = left
        this.top = top
        this.right = right
        this.bottom = bottom

        this.width = right - left + 1
        this.height = top - bottom + 1
    }

    public fun fitsInside(other: Box): Boolean {
        return fitsInside(other.left, other.top, other.right, other.bottom)
    }

    public fun fitsInside(otherLeft: Int, otherTop: Int, otherRight: Int, otherBottom: Int): Boolean {
        return otherLeft <= left && otherRight >= right && otherTop >= top && otherBottom <= bottom
    }

    public fun contains(x: Int, y: Int): Boolean {
        return right >= x && left <= x && top >= y && bottom <= y
    }

    public fun encloses(other: Box): Boolean {
        return encloses(other.left, other.top, other.right, other.bottom)
    }

    public fun encloses(other: Box, margin: Int): Boolean {
        return encloses(other.left - margin, other.top + margin, other.right + margin, other.bottom - margin)
    }

    public fun encloses(otherLeft: Int, otherTop: Int, otherRight: Int, otherBottom: Int): Boolean {
        return left <= otherLeft && right >= otherRight && top >= otherTop && bottom <= otherBottom
    }

    public fun strictlyEncloses(other: Box): Boolean {
        return strictlyEncloses(other.left, other.top, other.right, other.bottom)
    }

    public fun strictlyEncloses(otherLeft: Int, otherTop: Int, otherRight: Int, otherBottom: Int): Boolean {
        return left < otherLeft && right > otherRight && top > otherTop && bottom < otherBottom
    }

    public fun intersects(other: Box): Boolean {
        return intersects(
            other.left, other.top,
            other.right, other.bottom
        )
    }

    public fun intersects(otherLeft: Int, otherTop: Int, otherRight: Int, otherBottom: Int): Boolean {
        return left <= otherRight && right >= otherLeft && bottom <= otherTop && top >= otherBottom
    }

    public fun strictlyIntersects(other: Box): Boolean {
        return strictlyIntersects(
            other.left, other.top,
            other.right, other.bottom
        )
    }

    public fun strictlyIntersects(otherLeft: Int, otherTop: Int, otherRight: Int, otherBottom: Int): Boolean {
        return left < otherRight && right > otherLeft && bottom < otherTop && top > otherBottom
    }

    public fun compareBounds(other: Box): Boolean {
        return compareBounds(other.left, other.top, other.right, other.bottom)
    }

    public fun compareBounds(otherLeft: Int, otherTop: Int, otherRight: Int, otherBottom: Int): Boolean {
        return left == otherLeft && top == otherTop && right == otherRight && bottom == otherBottom
    }

    public abstract fun copy(): Box

    override fun toString(): String {
        return "Rectangle(" +
                "id=" + id +
                ", left=" + left +
                ", top=" + top +
                ", right=" + right +
                ", bottom=" + bottom +
                ", centerX=" + centerX +
                ", centerY=" + centerY +
                ", width=" + width +
                ", height=" + height +
                ')'
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Box) return false

        if (id != other.id) return false
        if (left != other.left) return false
        if (top != other.top) return false
        if (right != other.right) return false
        if (bottom != other.bottom) return false
        if (centerX != other.centerX) return false
        if (centerY != other.centerY) return false
        if (width != other.width) return false
        if (height != other.height) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id.toInt()
        result = 31 * result + left
        result = 31 * result + top
        result = 31 * result + right
        result = 31 * result + bottom
        result = 31 * result + centerX
        result = 31 * result + centerY
        result = 31 * result + width
        result = 31 * result + height

        return result
    }

}