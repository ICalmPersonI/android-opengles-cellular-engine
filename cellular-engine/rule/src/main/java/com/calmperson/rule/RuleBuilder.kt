package com.calmperson.rule

public class RuleBuilder {

    private constructor()

    public companion object {
        public fun withSelf(): RuleBuilder {
            return RuleBuilder().also { it.setRoot(WithSelf()) }
        }
        public fun countNeighbors(): RuleBuilder {
            return RuleBuilder().also { it.setRoot(CountNeighbors()) }
        }
        public fun returns(value: Int): RuleBuilder {
            return RuleBuilder().also { it.setRoot(Returns(value)) }
        }
    }

    private lateinit var root: Node
    private lateinit var curr: Node

    public fun ifGreater(value: Int, thenBranch: RuleBuilder, elseBranch: RuleBuilder): RuleBuilder {
        curr.next = IfNode(
            condition = Greater(value),
            thenBranch = thenBranch.root,
            elseBranch = elseBranch.root
        )
        curr = curr.next!!
        return this
    }

    public fun isEquals(value: Int, thenBranch: RuleBuilder, elseBranch: RuleBuilder): RuleBuilder {
        curr.next = IfNode(
            condition = Equals(value),
            thenBranch = thenBranch.root,
            elseBranch = elseBranch.root
        )
        curr = curr.next!!
        return this
    }

    public fun isIn(range: IntArray, thenBranch: RuleBuilder, elseBranch: RuleBuilder): RuleBuilder {
        curr.next = IfNode(
            condition = IsIn(range),
            thenBranch = thenBranch.root,
            elseBranch = elseBranch.root
        )
        curr = curr.next!!
        return this
    }

    public fun plus(b: Int): RuleBuilder {
        curr.next = Plus(b)
        curr = curr.next!!
        return this
    }

    public fun plusSelf(): RuleBuilder {
        curr.next = PlusSelf()
        curr = curr.next!!
        return this
    }

    public fun and(b: Int): RuleBuilder  {
        curr.next = And(b)
        curr = curr.next!!
        return this
    }

    public fun shr(b: Int): RuleBuilder {
        curr.next = Shr(b)
        curr = curr.next!!
        return this
    }

    public fun shl(b: Int): RuleBuilder {
        curr.next = Shl(b)
        curr = curr.next!!
        return this
    }

    public fun or(b: Int): RuleBuilder {
        curr.next = Or(b)
        curr = curr.next!!
        return this
    }

    public fun build(): Rule {
        return Rule(root)
    }

    private fun setRoot(node: Node) {
        this.root = node
        this.curr = this.root
    }
}