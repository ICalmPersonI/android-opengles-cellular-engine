package com.calmperson.rule_registry.rule_view.tree.node.group

data class LazyRef<T>(
    private var ref: T? = null
) {
    fun get(): T {
        if (ref == null) throw IllegalStateException()
        return ref!!
    }

    fun set(ref: T) {
        this.ref = ref
    }
}