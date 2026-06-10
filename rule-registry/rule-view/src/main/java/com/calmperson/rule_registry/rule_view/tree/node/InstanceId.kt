package com.calmperson.rule_registry.rule_view.tree.node

class InstanceId private constructor(val value: Int) {

    internal companion object {
        const val MAX_VALUE = 2000

        private var id: Int = 0

        fun next(): InstanceId {
            if (id + 1 > MAX_VALUE) throw IllegalStateException("Instance ID limit reached: maximum value is $MAX_VALUE.")
            return InstanceId(id++)
        }

        fun reset() {
            id = 0
        }
    }

}