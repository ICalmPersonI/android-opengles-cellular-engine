package com.calmperson.layout.impl

import com.calmperson.layout.api.Rectangle
import java.util.UUID

internal abstract class Box : Rectangle {

    private val _id: UUID

    private var _centerX: Int
    private var _centerY: Int

    private var _left: Int
    private var _top: Int
    private var _right: Int
    private var _bottom: Int

    private var _width: Int
    private var _height: Int

    override val id: UUID
        get() = _id

    override val centerX: Int
        get() = _centerX
    override val centerY: Int
        get() = _centerY

    override val left: Int
        get() = _left
    override val top: Int
        get() = _top
    override val right: Int
        get() = _right
    override val bottom: Int
        get() = _bottom

    override val width: Int
        get() = _width
    override val height: Int
        get() = _height

    constructor(id: UUID, left: Int, top: Int, right: Int, bottom: Int) {
        this._id = id

        this._centerX = (left + right) / 2
        this._centerY = (bottom + top) / 2

        this._left = left
        this._top = top
        this._right = right
        this._bottom = bottom

        this._width = right - left + 1
        this._height = top - bottom + 1
    }

    constructor(left: Int, top: Int, right: Int, bottom: Int) {
        this._id = UUID.randomUUID()

        this._centerX = (left + right) / 2
        this._centerY = (bottom + top) / 2

        this._left = left
        this._top = top
        this._right = right
        this._bottom = bottom

        this._width = right - left + 1
        this._height = top - bottom + 1
    }

    override fun update(centerX: Int, centerY: Int, left: Int, top: Int, right: Int, bottom: Int) {
        this._centerX = centerX
        this._centerY = centerY

        this._left = left
        this._top = top
        this._right = right
        this._bottom = bottom

        this._width = right - left + 1
        this._height = top - bottom + 1
    }

    override fun update(left: Int, top: Int, right: Int, bottom: Int) {
        this._centerX = (left + right) / 2
        this._centerY = (bottom + top) / 2

        this._left = left
        this._top = top
        this._right = right
        this._bottom = bottom

        this._width = right - left + 1
        this._height = top - bottom + 1
    }

    override fun fitsInside(other: Rectangle): Boolean {
        return fitsInside(other.left, other.top, other.right, other.bottom)
    }

    override fun fitsInside(otherLeft: Int, otherTop: Int, otherRight: Int, otherBottom: Int): Boolean {
        return otherLeft <= left && otherRight >= right && otherTop >= top && otherBottom <= bottom
    }

    override fun contains(x: Int, y: Int): Boolean {
        return right >= x && left <= x && top >= y && bottom <= y
    }

    override fun encloses(other: Rectangle): Boolean {
        return encloses(other.left, other.top, other.right, other.bottom)
    }

    override fun encloses(other: Rectangle, margin: Int): Boolean {
        return encloses(other.left - margin, other.top + margin, other.right + margin, other.bottom - margin)
    }

    override fun encloses(otherLeft: Int, otherTop: Int, otherRight: Int, otherBottom: Int): Boolean {
        return left <= otherLeft && right >= otherRight && top >= otherTop && bottom <= otherBottom
    }

    override fun strictlyEncloses(other: Rectangle): Boolean {
        return strictlyEncloses(other.left, other.top, other.right, other.bottom)
    }

    override fun strictlyEncloses(otherLeft: Int, otherTop: Int, otherRight: Int, otherBottom: Int): Boolean {
        return left < otherLeft && right > otherRight && top > otherTop && bottom < otherBottom
    }

    override fun intersects(other: Rectangle): Boolean {
        return intersects(
            other.left, other.top,
            other.right, other.bottom
        )
    }

    override fun intersects(otherLeft: Int, otherTop: Int, otherRight: Int, otherBottom: Int): Boolean {
        return left <= otherRight && right >= otherLeft && bottom <= otherTop && top >= otherBottom
    }

    override fun strictlyIntersects(other: Rectangle): Boolean {
        return strictlyIntersects(
            other.left, other.top,
            other.right, other.bottom
        )
    }

    override fun strictlyIntersects(otherLeft: Int, otherTop: Int, otherRight: Int, otherBottom: Int): Boolean {
        return left < otherRight && right > otherLeft && bottom < otherTop && top > otherBottom
    }

    override fun compareBounds(other: Rectangle): Boolean {
        return compareBounds(other.left, other.top, other.right, other.bottom)
    }

    override fun compareBounds(otherLeft: Int, otherTop: Int, otherRight: Int, otherBottom: Int): Boolean {
        return left == otherLeft && top == otherTop && right == otherRight && bottom == otherBottom
    }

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
        var result = id.hashCode()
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