package com.calmperson.cellular_engine.rule.impl

import com.calmperson.cellular_engine.rule.api.ActionOp
import com.calmperson.cellular_engine.rule.impl.RuleNodeIdGenerator.nextId
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
internal sealed class RuleNode {

    abstract val id: Int
    abstract var version: Int
    abstract val expression: String
    abstract val template: String
    abstract var left: RuleNode?
    abstract var right: RuleNode?

    @Serializable
    data class Initialization(
        @Transient override val id: Int = nextId(),
        override var version: Int = 0,
        override val expression: String
    ) : RuleNode() {

        var next: RuleNode?
            get() = left
            set(value) { left = value }

        override var left: RuleNode? = null
        override var right: RuleNode? = null

        override val template: String = "acc = ${expression};"
    }
    @Serializable
    data class Action(
        @Transient override val id: Int = nextId(),
        override var version: Int = 0,
        val op: ActionOp,
        override val expression: String
    ) : RuleNode() {
        var next: RuleNode?
            get() = left
            set(value) { left = value }

        override var left: RuleNode? = null
        override var right: RuleNode? = null

        override val template: String = "acc ${op.symbol}= ${expression};"
    }
    @Serializable
    data class Condition(
        @Transient override val id: Int = nextId(),
        override var version: Int = 0,
        override val expression: String
    ) : RuleNode() {
        var thenBranch: RuleNode?
            get() = left
            set(value) { left = value }

        var elseBranch: RuleNode?
            get() = right
            set(value) { right = value }

        override var left: RuleNode? = null
        override var right: RuleNode? = null

        override val template: String = "if (${expression}) { %s } else { %s }"
    }

    internal companion object {

        fun RuleNode?.copyNode(id: Int? = null): RuleNode? = when (this) {
            is Initialization -> Initialization(id ?: this.id, version, expression)
            is Condition -> Condition(id ?: this.id, version, expression)
            is Action -> Action(id ?: this.id, version, op, expression)
            null -> null
        }

    }

}
