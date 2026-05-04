package com.calmperson.rule_builder_fragment.rule_tree_view

import android.content.Context
import android.graphics.Color
import androidx.annotation.DrawableRes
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
import com.calmperson.rule_builder_fragment.rule_tree_view.RuleTreeUtils.getDistanceScaling

class RuleTreeNodeMetrics(
    val paddingStart: Float,
    val paddingEnd: Float,
    val paddingTop: Float,
    val paddingBottom: Float,
    val height: Float,
    val width: Float
)

sealed class RuleTreeNode(
    val id: UUID,
    val next: RuleTreeNode? = null,
    var depth: Int = 0,
    val backgroundColor: Int = Color.TRANSPARENT,
    var x: Float = 0f,
    var y: Float = 0f,
    var centerX: Float = 0f,
    var centerY: Float = 0f,
    var width: Float = 0f,
    var height: Float = 0f,
    var scaleX: Float = 1f,
    var scaleY: Float = 1f,
    var pressedX: Float? = null,
    var pressedY: Float? = null,
    var isVisible: Boolean = true,
    var isPressed: Boolean = false,
    var rippleProgress: Float = 0f,
) {

    open val bounds: FloatArray = FloatArray(8)

    override fun equals(other: Any?): Boolean {
        if (other !is RuleTreeNode) return false
        return other.id == this.id
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + depth
        result = 31 * result + backgroundColor
        result = 31 * result + x.hashCode()
        result = 31 * result + y.hashCode()
        result = 31 * result + centerX.hashCode()
        result = 31 * result + centerY.hashCode()
        result = 31 * result + width.hashCode()
        result = 31 * result + rippleProgress.hashCode()
        result = 31 * result + scaleX.hashCode()
        result = 31 * result + scaleY.hashCode()
        result = 31 * result + id.hashCode()
        result = 31 * result + bounds.contentHashCode()
        return result
    }


}

sealed class RuleTreeNodeGroup(
    id: UUID,
    val subTree: RuleTreeNode
) : RuleTreeNode(
    id = id
) {

    fun toList(): MutableList<RuleTreeNode> {
        val list = mutableListOf<RuleTreeNode>()

        fun helper(node: RuleTreeNode?) {
            if (node == null || node.id != id) return

            list.add(node)

            if (node is RuleTreeConditionNodeGroup.Body) {
                helper(node.condition.thenBranch)
                helper(node.condition.elseBranch)
                return
            }

            helper(node.next)
        }

        helper(subTree)

        return list
    }

}

sealed class RuleTreeIconNode(
    id: UUID,
    @get:DrawableRes val drawableResId: Int?,
    next: RuleTreeNode?,
    backgroundColor: Int = Color.TRANSPARENT,
    scaleX: Float,
    scaleY: Float,
    isVisible: Boolean
) : RuleTreeNode(
    id = id,
    next = next,
    backgroundColor = backgroundColor,
    width = 0f,
    height = 0f,
    scaleX = scaleX,
    scaleY = scaleY,
    isVisible = isVisible
)

sealed class RuleTreeTextNode(
    id: UUID,
    val text: String,
    next: RuleTreeNode?,
    backgroundColor: Int = Color.TRANSPARENT
): RuleTreeNode(
    id = id,
    next = next,
    backgroundColor = backgroundColor
)



class RuleTreeConditionNodeGroup private constructor(
    id: UUID,
    subTree: RuleTreeNode,
) : RuleTreeNodeGroup(
    id = id,
    subTree = subTree
) {

    companion object {

        fun create(
            id: UUID,
            prefixText: String,
            bodyText: String,
            thanBranch: RuleTreeNode?,
            thanBranchText: String,
            elseBranch: RuleTreeNode?,
            elseBranchText: String
        ): RuleTreeConditionNodeGroup = RuleTreeConditionNodeGroup(
            id = id,
            subTree =  Space(
                id = id,
                next = AddLeft(
                    id = id,
                    next = Edit(
                        id = id,
                        next = Delete(
                            id = id,
                            next = Body.create(
                                id = id,
                                prefixText = prefixText,
                                condition = bodyText,
                                thanBranch = AddRight(
                                    id = id,
                                    next = Space(
                                        id = id,
                                        next = thanBranch
                                    )
                                ),
                                thanBranchText = thanBranchText,
                                elseBranch = AddRight(
                                    id = id,
                                    next = Space(
                                        id = id,
                                        next = elseBranch
                                    )
                                ),
                                elseBranchText = elseBranchText
                            )
                        )
                    )
                )
            )
        )
    }

    class Body(
        id: UUID,
        text: String,
        val condition: Condition,
    ) : RuleTreeTextNode(
        id = id,
        text = text,
        next = condition,
        backgroundColor = Color.rgb(
            Random.nextInt(170, 220),
            Random.nextInt(190, 240),
            Random.nextInt(210, 255),
        )
    ) {

        companion object {

            fun create(
                id: UUID,
                prefixText: String,
                condition: String,
                thanBranch: RuleTreeNode?,
                thanBranchText: String,
                elseBranch: RuleTreeNode?,
                elseBranchText: String
            ): Body = Body(
                id = id,
                text = prefixText,
                condition = Condition(
                    id = id,
                    text = condition,
                    thenBranch = ThenBranchRoot(
                        id = id,
                        text = thanBranchText,
                        next = thanBranch
                    ),
                    elseBranch = ElseBranchRoot(
                        id = id,
                        text = elseBranchText,
                        next = elseBranch
                    ),
                )
            )
        }

        override val bounds: FloatArray = FloatArray(10 + 8 + 6)

        class Condition(
            id: UUID,
            text: String,
            val thenBranch: ThenBranchRoot,
            val elseBranch: ElseBranchRoot,
        ) : RuleTreeTextNode(id, text = text, next = null)

        class ThenBranchRoot(
            id: UUID,
            text: String,
            next: RuleTreeNode?
        ) : RuleTreeTextNode(
            id = id,
            text = text,
            next = next
        )

        class ElseBranchRoot(
            id: UUID,
            text: String,
            next: RuleTreeNode?
        ) : RuleTreeTextNode(
            id = id,
            text = text,
            next = next
        )
    }

}

class RuleTreeActionNodeGroup private constructor(
    id: UUID,
    subTree: RuleTreeNode,
) : RuleTreeNodeGroup(
    id = id,
    subTree = subTree
) {
    companion object {
        fun create(
            id: UUID,
            text: String,
            backgroundColor: Int,
            next: RuleTreeNode?
        ): RuleTreeActionNodeGroup = RuleTreeActionNodeGroup(
            id = id,
            subTree = Space(
                id = id,
                next = AddLeft(
                    id = id,
                    next = Edit(
                        id = id,
                        next = Delete(
                            id = id,
                            next = Body(
                                id = id,
                                text = text,
                                backgroundColor = backgroundColor,
                                next = AddRight(
                                    id = id,
                                    next = Space(
                                        id = id,
                                        next = next
                                    )
                                )
                            )
                        )

                    )
                )
            )
        )
    }

    class Body(
        id: UUID,
        text: String,
        next: RuleTreeNode?,
        backgroundColor: Int
    ) : RuleTreeTextNode(id, text = text, next = next, backgroundColor = backgroundColor)
}

class AddLeft(id: UUID, next: RuleTreeNode?) : RuleTreeIconNode(
    id = id,
    drawableResId = com.calmperson.rule_builder_fragment.R.drawable.plus,
    next = next,
    backgroundColor = Color.GRAY,
    scaleX = 0f,
    scaleY = 1f,
    isVisible = false
)
class AddRight(id: UUID, next: RuleTreeNode?) : RuleTreeIconNode(
    id = id,
    drawableResId = com.calmperson.rule_builder_fragment.R.drawable.plus,
    next = next,
    backgroundColor = Color.GRAY,
    scaleX = 0f,
    scaleY = 1f,
    isVisible = false
)
class Edit(id: UUID, next: RuleTreeNode?) : RuleTreeIconNode(
    id = id,
    drawableResId = com.calmperson.rule_builder_fragment.R.drawable.edit,
    next = next,
    backgroundColor = Color.GRAY,
    scaleX = 0f,
    scaleY = 1f,
    isVisible = false
)
class Delete(id: UUID, next: RuleTreeNode?) : RuleTreeIconNode(
    id = id,
    drawableResId = com.calmperson.rule_builder_fragment.R.drawable.trash,
    next = next,
    backgroundColor = Color.GRAY,
    scaleX = 0f,
    scaleY = 1f,
    isVisible = false
)

class Space(id: UUID, next: RuleTreeNode?) : RuleTreeNode(
    id = id,
    next = next,
    scaleX = 0f,
    scaleY = 1f,
    isVisible = false
)

fun Rule.parse(context: Context): RuleTreeNode? {

    fun Node?.parse(context: Context): RuleTreeNode? {
        if (this == null) return null

        if (this is ConditionNode) {
            return when (this) {

                is IsIn -> RuleTreeConditionNodeGroup.create(
                    id = this.id,
                    prefixText = context.resources.getString(R.string.begin_condition_node),
                    bodyText = context.resources.getString(R.string.cond_is_in, arr.joinToString()),
                    thanBranch = thenBranch.parse(context),
                    thanBranchText = context.resources.getString(R.string.then_branch),
                    elseBranchText = context.resources.getString(R.string.else_branch),
                    elseBranch = elseBranch.parse(context)
                )

                is Equals -> RuleTreeConditionNodeGroup.create(
                    id = this.id,
                    prefixText = context.resources.getString(R.string.begin_condition_node),
                    bodyText = context.resources.getString(R.string.cond_equals, arg),
                    thanBranch = thenBranch.parse(context),
                    thanBranchText = context.resources.getString(R.string.then_branch),
                    elseBranchText = context.resources.getString(R.string.else_branch),
                    elseBranch = elseBranch.parse(context)
                )

                else -> null
            }
        }


        return RuleTreeActionNodeGroup.create(
            id = this.id,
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
            backgroundColor = Color.rgb(
                Random.nextInt(170, 220),
                Random.nextInt(190, 240),
                Random.nextInt(210, 255),
            ),
            next = this.next.parse(context)
        )
    }

    return root.parse(context)
}

fun RuleTreeNode.measureBounds() = if (this is RuleTreeConditionNodeGroup.Body) {
    bounds[0] = x
    bounds[1] = y

    bounds[2] = condition.thenBranch.x + condition.thenBranch.width
    bounds[3] = condition.thenBranch.y

    bounds[4] = condition.thenBranch.x + condition.thenBranch.width
    bounds[5] = condition.thenBranch.y + condition.thenBranch.height

    bounds[6] = condition.thenBranch.x
    bounds[7] = condition.thenBranch.y + condition.thenBranch.height

    bounds[8] = condition.elseBranch.x
    bounds[9] = condition.elseBranch.y

    bounds[10] = condition.elseBranch.x + condition.elseBranch.width
    bounds[11] = condition.elseBranch.y

    bounds[12] = condition.elseBranch.x + condition.elseBranch.width
    bounds[13] = condition.elseBranch.y + condition.elseBranch.height

    bounds[14] = condition.elseBranch.x
    bounds[15] = condition.elseBranch.y + condition.elseBranch.height

    val scaleFactor = getDistanceScaling(to = condition.elseBranch)
    bounds[16] = condition.x + condition.width * (scaleFactor)
    bounds[17] = condition.elseBranch.y + condition.elseBranch.height

    bounds[18] = condition.x
    bounds[19] = condition.y + height

    bounds[20] = x
    bounds[21] = y + height

    bounds[22] = x
    bounds[23] = y

} else {

    bounds[0] = x
    bounds[1] = y

    bounds[2] = x + width
    bounds[3] = y

    bounds[4] = x + width
    bounds[5] = y + height

    bounds[6] = x
    bounds[7] = y + height
}


