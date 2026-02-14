package com.calmperson.layout.dynamic_tree.impl

import com.calmperson.layout.dynamic_tree.api.DynamicTree
import com.calmperson.layout.dynamic_tree.api.PlacementResolver

class PlacementResolverImpl : PlacementResolver {

    companion object {
        init {
            System.loadLibrary("dynamic_tree")
        }
    }

    private val handle: Long

    constructor() {
        this.handle = create()
    }

    override fun resolve(tree: DynamicTree, minX: Int, minY: Int, maxX: Int, maxY: Int): IntArray {
        return resolve(handle, tree.handle, minX, minY, maxX, maxY)
    }

    override fun destroy() {
        destroy(handle)
    }

    private external fun create(): Long
    private external fun resolve(handle: Long, treeHandle: Long, minX: Int, minY: Int, maxX: Int, maxY: Int): IntArray
    private external fun destroy(handle: Long)


}