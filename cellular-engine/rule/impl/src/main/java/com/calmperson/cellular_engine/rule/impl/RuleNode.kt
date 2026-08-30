package com.calmperson.cellular_engine.rule.impl

import com.calmperson.cellular_engine.rule.api.ActionOp
import com.calmperson.cellular_engine.rule.api.RuleNodeType
import kotlinx.serialization.Serializable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@Serializable
@OptIn(ExperimentalUuidApi::class)
internal sealed class RuleNode {

    abstract val id: Uuid
    abstract val version: Int
    abstract val expression: String
    abstract var left: RuleNode?
    abstract var right: RuleNode?

    @Serializable
    data class Initialization(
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
    @Serializable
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
    @Serializable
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
            is Initialization -> Initialization(id, version, expression)
            is Condition -> Condition(id, version, expression)
            is Action -> Action(id, version, op, expression)
        }

        fun RuleNode.type(): RuleNodeType = when (this) {
            is Initialization -> RuleNodeType.Set
            is Action -> RuleNodeType.Action
            is Condition -> RuleNodeType.Condition
        }

    }

}
