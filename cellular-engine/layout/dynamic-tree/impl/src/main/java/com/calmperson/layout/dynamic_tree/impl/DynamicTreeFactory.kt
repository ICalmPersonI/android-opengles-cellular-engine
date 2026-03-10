package com.calmperson.layout.dynamic_tree.impl

import com.calmperson.layout.dynamic_tree.api.DynamicTree

object DynamicTreeFactory {
    fun create(): DynamicTree {
        return DynamicTreeImpl()
    }
}