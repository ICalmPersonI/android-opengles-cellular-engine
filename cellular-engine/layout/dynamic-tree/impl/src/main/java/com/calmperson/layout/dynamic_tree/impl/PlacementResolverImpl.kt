package com.calmperson.layout.dynamic_tree.impl

import com.calmperson.layout.dynamic_tree.api.DynamicTree
import com.calmperson.layout.dynamic_tree.api.PlacementResolver

class PlacementResolverImpl : PlacementResolver {

    companion object {
        init {
            System.loadLibrary("dynamic_tree")
        }
    }

    override fun resolve(tree: DynamicTree, minX: Int, minY: Int, maxX: Int, maxY: Int): IntArray {
        if (tree !is DynamicTreeImpl) {
            throw IllegalStateException("Type mismatch. Required internal type: ${DynamicTreeImpl::class.simpleName}, actual: ${tree::class.qualifiedName}")
        }
        return resolve(tree.getHandle(), minX, minY, maxX, maxY)
    }

    private external fun resolve(treeHandle: Long, minX: Int, minY: Int, maxX: Int, maxY: Int): IntArray

}