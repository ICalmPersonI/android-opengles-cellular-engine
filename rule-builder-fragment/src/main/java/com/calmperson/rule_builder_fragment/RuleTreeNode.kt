package com.calmperson.rule_builder_fragment

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import com.calmperson.rule.And
import com.calmperson.rule.ConditionNode
import com.calmperson.rule.CountNeighbors
import com.calmperson.rule.Equals
import com.calmperson.rule.IsIn
import com.calmperson.rule.Node
import com.calmperson.rule.Not
import com.calmperson.rule.Or
import com.calmperson.rule.PlusSelf
import com.calmperson.rule.Returns
import com.calmperson.rule.Rule
import com.calmperson.rule.Shl
import com.calmperson.rule.Shr
import com.calmperson.rule.SumNeighbors
import com.calmperson.rule.WithSelf
import com.calmperson.rule.Xor
import java.util.UUID
import kotlin.random.Random
import com.calmperson.resources.R

sealed class RuleTreeNode(
    val id: String = UUID.randomUUID().toString(),
    val next: RuleTreeNode? = null,
    val text: String,
    val textSize: Float = 14f,
    val typeface: Typeface = Typeface.DEFAULT,
    var x: Float = 0f,
    var y: Float = 0f,
    var centerX: Float = 0f,
    var centerY: Float = 0f,
    var paddingStart: Float = 14f,
    var paddingEnd: Float = 14f,
    var paddingTop: Float = 14f,
    var paddingBottom: Float = 14f,
    var width: Float = 0f,
    var height: Float = 0f,
    val color: Int = Color.TRANSPARENT,
    var depth: Int = 0,
    var rippleProgress: Float = 0f,
) {

    open val bounds: FloatArray = FloatArray(8)

    override fun equals(other: Any?): Boolean {
        if (other !is RuleTreeNode) return false
        return other.id == this.id
    }

    override fun hashCode(): Int {
        var result = textSize.hashCode()
        result = 31 * result + x.hashCode()
        result = 31 * result + y.hashCode()
        result = 31 * result + centerX.hashCode()
        result = 31 * result + centerY.hashCode()
        result = 31 * result + paddingStart.hashCode()
        result = 31 * result + paddingEnd.hashCode()
        result = 31 * result + paddingTop.hashCode()
        result = 31 * result + paddingBottom.hashCode()
        result = 31 * result + width.hashCode()
        result = 31 * result + height.hashCode()
        result = 31 * result + color
        result = 31 * result + depth
        result = 31 * result + rippleProgress.hashCode()
        result = 31 * result + id.hashCode()
        result = 31 * result + (next?.hashCode() ?: 0)
        result = 31 * result + text.hashCode()
        result = 31 * result + typeface.hashCode()
        return result
    }

}

class RuleTreeConditionNode(
    text: String,
    val thenBranch: Than,
    var elseBranches: Array<Else>,
) : RuleTreeNode(
    text = text,
    depth = 0
)

class If(
    val condition: RuleTreeConditionNode,
    text: String,
) : RuleTreeNode(
    text = text,
    color = Color.BLACK,
    depth = 0,
    next = condition
) {
    override val bounds: FloatArray = FloatArray(10 + 8 * condition.elseBranches.size + 6)
}

class Than(
    next: RuleTreeNode? = null,
    text: String,
) : RuleTreeNode(
    text = text,
    color = Color.BLACK,
    depth = 0,
    next = next
)

class Else(
    next: RuleTreeNode? = null,
    text: String
) : RuleTreeNode(
    text = text,
    color = Color.BLACK,
    depth = 0,
    next = next
)

class SimpleNode(
    text: String, next: RuleTreeNode? = null,
    color: Int = Color.BLACK,
) : RuleTreeNode(
    text = text,
    color = color,
    depth = 0,
    next = next
)

fun Rule.parse(context: Context): RuleTreeNode? {

    fun Node?.parse(context: Context): RuleTreeNode? {
        if (this == null) return null

        if (this is ConditionNode) {
            return when (this) {
                is IsIn -> If(
                    condition = RuleTreeConditionNode(
                        text = context.resources.getString(R.string.cond_is_in, arr.joinToString()),
                        thenBranch = Than(next = thenBranch.parse(context), text = context.resources.getString(R.string.then_branch)),
                        elseBranches = arrayOf(Else(next = elseBranch?.parse(context), text = context.resources.getString(R.string.else_branch)))
                    ),
                    text = context.resources.getString(R.string.begin_condition_node)
                )

                is Equals -> If(
                    condition = RuleTreeConditionNode(
                        text = context.resources.getString(R.string.cond_equals, arg),
                        thenBranch = Than(next = thenBranch.parse(context), text = context.resources.getString(R.string.then_branch)),
                        elseBranches = arrayOf(Else(next = elseBranch?.parse(context), text = context.resources.getString(R.string.else_branch)))
                    ),
                    text = context.resources.getString(R.string.begin_condition_node)
                )

                else -> null
            }
        }

        return SimpleNode(
            text = when (this) {
                is WithSelf -> context.resources.getString(R.string.op_with_self)
                is CountNeighbors -> context.resources.getString(R.string.op_count_neighbors)
                is SumNeighbors -> context.resources.getString(R.string.op_sum_neighbors)
                is PlusSelf -> context.resources.getString(R.string.op_plus_self)
                is Returns -> context.resources.getString(R.string.op_returns, arg)
                is And -> context.resources.getString(R.string.op_and, arg)
                is Or -> context.resources.getString(R.string.op_or, arg)
                is Xor -> context.resources.getString(R.string.op_xor, arg)
                is Shr -> context.resources.getString(R.string.op_shr, arg)
                is Shl -> context.resources.getString(R.string.op_shl, arg)
                is Not -> context.resources.getString(R.string.op_not)
                else -> context.resources.getString(R.string.op_unknown)
            },
            color = Color.rgb(
                Random.nextInt(170, 220),
                Random.nextInt(190, 240),
                Random.nextInt(210, 255),
            ),
            next = this.next.parse(context)
        )
    }

    return root.parse(context)
}


