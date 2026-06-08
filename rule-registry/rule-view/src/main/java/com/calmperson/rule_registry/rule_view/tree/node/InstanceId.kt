package com.calmperson.rule_registry.rule_view.tree.node

@JvmInline
value class InstanceId(val value: Int) {

    internal companion object {
        var id: Int = 0
        fun next(): InstanceId = InstanceId(id++)
        fun reset() {
            id = 0
        }
    }

}