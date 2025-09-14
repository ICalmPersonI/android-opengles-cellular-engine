package com.calmperson.cellularengine.domain.quadtree


public abstract class Rectangle {
    public val id: Short

    protected var x: Int
    protected var y: Int

    protected var left: Int
    protected var top: Int
    protected var right: Int
    protected var bottom: Int

    protected var layer: Short

    public var width: Int
        protected set
    public var height: Int
        protected set

    public constructor(id: Short, x: Int, y: Int, left: Int, top: Int, right: Int, bottom: Int, layer: Short) {
        this.id = id
        this.x = x
        this.y = y
        this.left = left
        this.top = top
        this.right = right
        this.bottom = bottom
        this.width = right - left + 1
        this.height = top - bottom + 1
        this.layer = layer
    }

    public constructor(x: Int, y: Int, left: Int, top: Int, right: Int, bottom: Int) {
        this.id = -1
        this.x = x
        this.y = y
        this.left = left
        this.top = top
        this.right = right
        this.bottom = bottom
        this.width = right - left + 1
        this.height = top - bottom + 1
        this.layer = 0
    }

    public fun fitsInside(rectangle: Rectangle): Boolean {
        return rectangle.left <= left && rectangle.right >= right && rectangle.top >= top && rectangle.bottom <= bottom
    }

    public fun fitsInside(rectLeft: Int, rectTop: Int, rectRight: Int, rectBottom: Int): Boolean {
        return rectLeft <= left && rectRight >= right && rectTop >= top && rectBottom <= bottom
    }

    public fun contains(x: Int, y: Int): Boolean {
        return right >= x && left <= x && top >= y && bottom <= y
    }

    public fun intersects(rectangle: Rectangle): Boolean {
        return left <= rectangle.right && right >= rectangle.left && bottom <= rectangle.top && top >= rectangle.bottom
    }

    public fun intersects(rectLeft: Int, rectTop: Int, rectRight: Int, rectBottom: Int): Boolean {
        return left <= rectRight && right >= rectLeft && bottom <= rectTop && top >= rectBottom
    }

    public abstract fun copy(): Rectangle

    override fun toString(): String {
        return "Rectangle{" +
                "id=" + id +
                ", left=" + left +
                ", top=" + top +
                ", right=" + right +
                ", bottom=" + bottom +
                ", x=" + x +
                ", y=" + y +
                ", width=" + width +
                ", height=" + height +
                ", layer=" + layer +
                '}'
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Rectangle) return false

        if (id != other.id) return false
        if (left != other.left) return false
        if (top != other.top) return false
        if (right != other.right) return false
        if (bottom != other.bottom) return false
        if (x != other.x) return false
        if (y != other.y) return false
        if (width != other.width) return false
        if (height != other.height) return false
        if (layer != other.layer) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id.toInt()
        result = 31 * result + left
        result = 31 * result + top
        result = 31 * result + right
        result = 31 * result + bottom
        result = 31 * result + x
        result = 31 * result + y
        result = 31 * result + width
        result = 31 * result + height
        result = 31 * result + layer
        return result
    }

}