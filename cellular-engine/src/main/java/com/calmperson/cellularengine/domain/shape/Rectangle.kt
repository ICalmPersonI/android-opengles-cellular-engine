package com.calmperson.cellularengine.domain.shape

public abstract class Rectangle {

    public companion object {

        private class Box(
            left: Int, top: Int, right: Int, bottom: Int
        ) : Rectangle(left, top, right, bottom) {
            override fun copy(): Rectangle {
                return Box(left, top, right, bottom)
            }
        }

        public fun of(left: Int, top: Int, right: Int, bottom: Int): Rectangle {
            return Box(left, top, right, bottom)
        }
    }

    public val id: Int

    public var centerX: Int
    public var centerY: Int

    public var left: Int
    public var top: Int
    public var right: Int
    public var bottom: Int

    public var width: Int
        protected set
    public var height: Int
        protected set

    public constructor(selfId: Int, centerX: Int, centerY: Int, left: Int, top: Int, right: Int, bottom: Int) {
        this.id = selfId

        this.centerX = centerX
        this.centerY = centerY

        this.left = left
        this.top = top
        this.right = right
        this.bottom = bottom

        this.width = right - left
        this.height = top - bottom
    }

    public constructor(id: Int, left: Int, top: Int, right: Int, bottom: Int) {
        this.id = id

        this.centerX = (left + right) / 2
        this.centerY = (bottom + top) / 2

        this.left = left
        this.top = top
        this.right = right
        this.bottom = bottom

        this.width = right - left
        this.height = top - bottom
    }

    public constructor(left: Int, top: Int, right: Int, bottom: Int) {
        this.id = -1

        this.centerX = (left + right) / 2
        this.centerY = (bottom + top) / 2

        this.left = left
        this.top = top
        this.right = right
        this.bottom = bottom

        this.width = right - left
        this.height = top - bottom
    }

    public fun update(centerX: Int, centerY: Int, left: Int, top: Int, right: Int, bottom: Int) {
        this.centerX = centerX
        this.centerY = centerY

        this.left = left
        this.top = top
        this.right = right
        this.bottom = bottom

        this.width = right - left
        this.height = top - bottom
    }

    public fun update(left: Int, top: Int, right: Int, bottom: Int) {
        this.centerX = (left + right) / 2
        this.centerY = (bottom + top) / 2

        this.left = left
        this.top = top
        this.right = right
        this.bottom = bottom

        this.width = right - left
        this.height = top - bottom
    }

    public fun fitsInside(rectangle: Rectangle): Boolean {
        return fitsInside(rectangle.left, rectangle.top, rectangle.right, rectangle.bottom)
    }

    public fun fitsInside(rectLeft: Int, rectTop: Int, rectRight: Int, rectBottom: Int): Boolean {
        return rectLeft <= left && rectRight >= right && rectTop >= top && rectBottom <= bottom
    }

    public fun contains(x: Int, y: Int): Boolean {
        return right >= x && left <= x && top >= y && bottom <= y
    }

    public fun encloses(rectangle: Rectangle): Boolean {
        return encloses(rectangle.left, rectangle.top, rectangle.right, rectangle.bottom)
    }

    public fun encloses(rectangle: Rectangle, margin: Int): Boolean {
        return encloses(rectangle.left - margin, rectangle.top + margin, rectangle.right + margin, rectangle.bottom - margin)
    }

    public fun encloses(rectLeft: Int, rectTop: Int, rectRight: Int, rectBottom: Int): Boolean {
        return left <= rectLeft && right >= rectRight && top >= rectTop && bottom <= rectBottom
    }

    public fun strictlyEncloses(rectangle: Rectangle): Boolean {
        return strictlyEncloses(rectangle.left, rectangle.top, rectangle.right, rectangle.bottom)
    }

    public fun strictlyEncloses(rectLeft: Int, rectTop: Int, rectRight: Int, rectBottom: Int): Boolean {
        return left < rectLeft && right > rectRight && top > rectTop && bottom < rectBottom
    }

    public fun intersects(rectangle: Rectangle): Boolean {
        return intersects(
            rectangle.left, rectangle.top,
            rectangle.right, rectangle.bottom
        )
    }

    public fun intersects(rectLeft: Int, rectTop: Int, rectRight: Int, rectBottom: Int): Boolean {
        return left <= rectRight && right >= rectLeft && bottom <= rectTop && top >= rectBottom
    }

    public fun strictlyIntersects(rectangle: Rectangle): Boolean {
        return strictlyIntersects(
            rectangle.left, rectangle.top,
            rectangle.right, rectangle.bottom
        )
    }

    public fun strictlyIntersects(rectLeft: Int, rectTop: Int, rectRight: Int, rectBottom: Int): Boolean {
        return left < rectRight && right > rectLeft && bottom < rectTop && top > rectBottom
    }

    public abstract fun copy(): Rectangle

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
        if (other !is Rectangle) return false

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
        var result = id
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