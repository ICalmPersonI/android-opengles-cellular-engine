package com.calmperson.cellular_engine.rule.impl

import com.calmperson.cellular_engine.rule.api.action_op.ActionOp
import com.calmperson.cellular_engine.rule.api.node.RuleNodeType
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal sealed class RuleNode {

    abstract val id: Uuid
    abstract val version: Int
    abstract val expression: String
    abstract var left: RuleNode?
    abstract var right: RuleNode?

    data class Set(
        override val id: Uuid = Uuid.random(),
        override val version: Int = 0,
        override val expression: String
    ) : RuleNode() {

        var next: RuleNode?
            get() = left
            set(value) { left = value }

        override var left: RuleNode? = null
        override var right: RuleNode? = null
    }

    data class Action(
        override val id: Uuid = Uuid.random(),
        override val version: Int = 0,
        val op: ActionOp,
        override val expression: String
    ) : RuleNode() {
        var next: RuleNode?
            get() = left
            set(value) { left = value }

        override var left: RuleNode? = null
        override var right: RuleNode? = null
    }

    data class Condition(
        override val id: Uuid = Uuid.random(),
        override val version: Int = 0,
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
    }

    internal companion object {

        fun RuleNode.copyNode(id: Uuid = this.id, version: Int = this.version): RuleNode = when (this) {
            is Set -> Set(id, version, expression)
            is Condition -> Condition(id, version, expression)
            is Action -> Action(id, version, op, expression)
        }

        fun RuleNode.type(): RuleNodeType = when (this) {
            is Set -> RuleNodeType.Set
            is Action -> RuleNodeType.Action
            is Condition -> RuleNodeType.Condition
        }

    }

}
