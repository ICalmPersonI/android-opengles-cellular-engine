package com.calmperson.rule_builder_fragment.rule_tree_view.tree.node

import android.graphics.Color
import androidx.annotation.DrawableRes
import com.calmperson.rule_builder_fragment.R
import java.util.UUID
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min

@JvmInline
value class DomainId(val value: UUID)
@JvmInline
value class InstanceId(val value: UUID)

abstract class RuleTreeNode(
    val domainId: DomainId,
    val instanceId: InstanceId,

    val width: Float,
    val height: Float,
    val level: Float,

    val params: Params
) {

    data class Params(
        var x: Float = 0f,
        var y: Float = 0f,

        var padding: Float = 0f,

        var scaleWidth: Float = 1f,
        var scaleHeight: Float = 1f,
        var scaleLevel: Float = 1f,

        var alpha: Float = 1f,
        var backgroundColor: Int = Color.TRANSPARENT,
        var isVisible: Boolean = true,

        var isPressed: Boolean = false,
        var rippleProgress: Float = 0f,

        var isClickable: Boolean = true,
        var localPressedX: Float = 0f,
        var localPressedY: Float = 0f
    )

    data class Bounds(var left: Float, var top: Float, var right: Float, var bottom: Float)

    val centerX: Float
        get() = params.x + (width + params.padding + params.padding) / 2f
    val centerY: Float
        get() = params.y + (height + params.padding + params.padding) / 2f

    val scaledWidth: Float
        get() = (width + params.padding + params.padding) * params.scaleWidth
    val scaledHeight: Float
        get() = (height + params.padding + params.padding) * params.scaleHeight

    val scaledLevel: Float
        get() = level * params.scaleLevel

    open val points = FloatArray(8)

    abstract fun getPoints(nodes: Map<InstanceId, RuleTreeNode>): FloatArray
    abstract fun copy(): RuleTreeNode


    private val bounds = Bounds(0f, 0f, 0f, 0f)

    fun computeBounds(points: FloatArray): Bounds {
        var left = Float.MAX_VALUE
        var top = Float.MAX_VALUE
        var right = Float.MIN_VALUE
        var bottom = Float.MIN_VALUE

        val size = points.size
        for (i in 0 until size - 1 step 2) {
            val x = points[i]
            val y = points[i + 1]
            left = min(left, x)
            top = min(top, y)
            right = max(right, x)
            bottom = max(bottom, y)
        }

        bounds.left = left
        bounds.top = top
        bounds.right = right
        bounds.bottom = bottom

        return bounds
    }

    fun getDistanceScaling(to: RuleTreeNode): Float {
        val d = to.scaledLevel - this.scaledLevel
        val k = 0.1f
        return exp(-k * d)
    }

    fun getAlpha(): Int = (params.alpha * 255f).toInt()

    fun calculateLevelScale(oldLevel: Float): Float {
        return if (level != 0f) oldLevel / level else 0f
    }

    fun setPressPoint(worldX: Float, worldY: Float) {
        params.localPressedX = worldX - params.x
        params.localPressedY = worldY - params.y
    }

    fun applyTo(node: RuleTreeNode) {
        node.params.padding = this.params.padding
        node.params.scaleWidth = this.params.scaleWidth
        node.params.scaleHeight = this.params.scaleHeight
        node.params.scaleLevel = this.params.scaleLevel
        node.params.backgroundColor = this.params.backgroundColor
        node.params.alpha = this.params.alpha
        node.params.localPressedX = this.params.localPressedX
        node.params.localPressedY = this.params.localPressedY
        node.params.isVisible = this.params.isVisible
        node.params.isPressed = this.params.isPressed
        node.params.rippleProgress = this.params.rippleProgress
    }

}

abstract class RuleTreeIconNode(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    level: Float,
    params: Params,
    @get:DrawableRes val drawableResId: Int?,
) : RuleTreeNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    level = level,
    params = params
) {
    override fun getPoints(nodes: Map<InstanceId, RuleTreeNode>): FloatArray = points
}

abstract class RuleTreeTextNode(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    level: Float,
    params: Params,
    val text: String,
) : RuleTreeNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    level = level,
    params = params
) {
    override fun getPoints(nodes: Map<InstanceId, RuleTreeNode>): FloatArray = points
}

open class AddLeftButton(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    level: Float,
    params: Params
) : RuleTreeIconNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    level = level,
    params = params,
    drawableResId = R.drawable.plus
) {

    override fun copy(): AddLeftButton = AddLeftButton(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
        level = level,
        params = params.copy()
    )

}

open class AddRightButton(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    level: Float,
    params: Params,
) : RuleTreeIconNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    level = level,
    params = params,
    drawableResId = R.drawable.plus
) {

    override fun copy(): AddRightButton = AddRightButton(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
        level = level,
        params = params.copy()
    )

}


class Space(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    level: Float,
    params: Params
) : RuleTreeIconNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    level = level,
    params = params,
    drawableResId = null
) {

    override fun copy(): Space = Space(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
        level = level,
        params = params.copy()
    )

}


class RootAddRightButton(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    level: Float,
    params: Params
) : AddRightButton(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    level = level,
    params = params,
) {

    override fun copy(): RootAddRightButton = RootAddRightButton(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
        level = level,
        params = params.copy()
    )

}

class ActionNodeAddRightButton(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    level: Float,
    params: Params,
) : AddRightButton(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    level = level,
    params = params
) {

    override fun copy(): ActionNodeAddRightButton = ActionNodeAddRightButton(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
        level = level,
        params = params.copy()
    )

}

class ThenBranchAddRightButton(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    level: Float,
    params: Params,
) : AddRightButton(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    level = level,
    params = params
) {

    override fun copy(): ThenBranchAddRightButton = ThenBranchAddRightButton(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
        level = level,
        params = params.copy()
    )

}

class ElseBranchAddRightButton(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    level: Float,
    params: Params
) : AddRightButton(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    level = level,
    params = params.copy()
) {

    override fun copy(): ElseBranchAddRightButton = ElseBranchAddRightButton(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
        level = level,
        params = params.copy()
    )

}

class EditButton(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    level: Float,
    params: Params,
) : RuleTreeIconNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    level = level,
    params = params,
    drawableResId = R.drawable.edit
) {

    override fun copy(): EditButton = EditButton(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
        level = level,
        params = params.copy()
    )

}

class DeleteButton(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    level: Float,
    params: Params,
) : RuleTreeIconNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    level = level,
    params = params,
    drawableResId = R.drawable.trash
) {

    override fun copy(): DeleteButton = DeleteButton(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
        level = level,
        params = params.copy()
    )

}

class RootNodeBody(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    level: Float,
    params: Params,
    text: String
) : RuleTreeTextNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    level = level,
    params = params,
    text = text
) {

    override fun copy(): RootNodeBody = RootNodeBody(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
        level = level,
        params = params.copy(),
        text = text
    )

}

class ActionNodeBody(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    level: Float,
    params: Params,
    text: String
) : RuleTreeTextNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    level = level,
    params = params,
    text = text
) {

    override fun copy(): ActionNodeBody = ActionNodeBody(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
        level = level,
        params = params.copy(),
        text = text
    )

}


class ThenBranchRoot(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    level: Float,
    params: Params,
    text: String
) : RuleTreeTextNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    level = level,
    params = params,
    text = text
) {
    override fun copy(): ThenBranchRoot = ThenBranchRoot(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
        level = level,
        params = params.copy(),
        text = text
    )
}

class ElseBranchRoot(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    level: Float,
    params: Params,
    text: String
) : RuleTreeTextNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    level = level,
    params = params,
    text = text
) {
    override fun copy(): ElseBranchRoot = ElseBranchRoot(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
        level = level,
        params = params.copy(),
        text = text
    )
}


class ConditionNodeBodyPrefix(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    level: Float,
    params: Params,
    text: String
) : RuleTreeTextNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    level = level,
    params = params,
    text = text
) {
    override fun copy(): ConditionNodeBodyPrefix = ConditionNodeBodyPrefix(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
        level = level,
        params = params.copy(),
        text = text
    )
}

class ConditionNodeBody(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    level: Float,
    params: Params,
    text: String,

    val prefixId: InstanceId,
    val thenBranchRootId: InstanceId,
    val elseBranchRootId: InstanceId
) : RuleTreeTextNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    level = level,
    params = params,
    text = text
) {

    override val points = FloatArray(24)

    override fun getPoints(nodes: Map<InstanceId, RuleTreeNode>): FloatArray {
        val prefix = nodes[prefixId]!!
        val condition = nodes[this.instanceId]!!
        val thenBranchRoot = nodes[thenBranchRootId]!!
        val elseBranchRoot = nodes[elseBranchRootId]!!

        points[0] = prefix.params.x
        points[1] = prefix.params.y

        points[2] = thenBranchRoot.params.x + thenBranchRoot.scaledWidth
        points[3] = thenBranchRoot.params.y

        points[4] = thenBranchRoot.params.x + thenBranchRoot.scaledWidth
        points[5] = thenBranchRoot.params.y + thenBranchRoot.scaledHeight

        points[6] = thenBranchRoot.params.x
        points[7] = thenBranchRoot.params.y + thenBranchRoot.scaledHeight

        points[8] = elseBranchRoot.params.x
        points[9] = elseBranchRoot.params.y

        points[10] = elseBranchRoot.params.x + elseBranchRoot.scaledWidth
        points[11] = elseBranchRoot.params.y

        points[12] = elseBranchRoot.params.x + elseBranchRoot.scaledWidth
        points[13] = elseBranchRoot.params.y + elseBranchRoot.scaledHeight

        points[14] = elseBranchRoot.params.x
        points[15] = elseBranchRoot.params.y + elseBranchRoot.scaledHeight

        val scaleFactor = condition.getDistanceScaling(to = elseBranchRoot)
        points[16] = condition.params.x + condition.scaledWidth * (scaleFactor)
        points[17] = elseBranchRoot.params.y + elseBranchRoot.scaledHeight

        points[18] = condition.params.x
        points[19] = condition.params.y + condition.scaledHeight

        points[20] = prefix.params.x
        points[21] = prefix.params.y + prefix.scaledHeight

        points[22] = prefix.params.x
        points[23] = prefix.params.y

        return points
    }

    override fun copy(): ConditionNodeBody = ConditionNodeBody(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
        level = level,
        params = params.copy(),

        text = text,

        prefixId = prefixId,
        thenBranchRootId = thenBranchRootId,
        elseBranchRootId = elseBranchRootId
    )

}