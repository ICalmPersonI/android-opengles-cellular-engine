package com.calmperson.api

import it.unimi.dsi.fastutil.objects.ObjectArrayList

public interface AABBTree {
    public fun <T : Rectangle> get(id: Short, tClass: Class<T>): T?
    public fun <T : Rectangle> get(x: Int, y: Int, tClass: Class<T>): T?
    public fun get(
        minX: Int, minY: Int, maxX: Int, maxY: Int,
    ): ObjectArrayList<Rectangle>
    public fun hasCollision(rectangle: Rectangle): Boolean
    public fun hasCollision(left: Int, top: Int, right: Int, bottom: Int): Boolean
}