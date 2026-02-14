package com.calmperson.layout.dynamic_tree.api

interface PlacementResolver {
    fun resolve(tree: DynamicTree, minX: Int, minY: Int, maxX: Int, maxY: Int): IntArray
    fun destroy()
}