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

sealed class RuleTreeNode(
    val domainId: DomainId,
    val instanceId: InstanceId,

    val width: Float,
    val height: Float,
    val padding: Float,
    val level: Float,

    var x: Float = 0f,
    var y: Float = 0f,

    var scaleWidth: Float = 1f,
    var scaleHeight: Float = 1f,
    var scaleLevel: Float = 1f,

    var alpha: Float = 1f,
    var backgroundColor: Int = Color.TRANSPARENT,
    var isVisible: Boolean = true,

    val isClickable: Boolean = true,
    var isPressed: Boolean = false,
    var rippleProgress: Float = 0f,
) {

    data class Bounds(var left: Float, var top: Float, var right: Float, var bottom: Float)


    val centerX: Float
        get() = x + (width + padding + padding) / 2f
    val centerY: Float
        get() = y + (height + padding + padding) / 2f

    val scaledWidth: Float
        get() = (width + padding + padding) * scaleWidth
    val scaledHeight: Float
        get() = (height + padding + padding) * scaleHeight

    val scaledLevel: Float
        get() = level * scaleLevel

    var localPressedX: Float = 0f
        protected set
    var localPressedY: Float = 0f
        protected set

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

    fun getAlpha(): Int = (alpha * 255f).toInt()

    fun calculateLevelScale(oldLevel: Float): Float {
        return if (level != 0f) oldLevel / level else 0f
    }

    fun setPressPoint(worldX: Float, worldY: Float) {
        localPressedX = worldX - x
        localPressedY = worldY - y
    }

    fun applyTo(node: RuleTreeNode) {
        node.scaleWidth = this.scaleWidth
        node.scaleHeight = this.scaleHeight
        node.scaleLevel = this.scaleLevel
        node.backgroundColor = this.backgroundColor
        node.alpha = this.alpha
        node.localPressedX = this.localPressedX
        node.localPressedY = this.localPressedY
        node.isVisible = this.isVisible
        node.isPressed = this.isPressed
        node.rippleProgress = this.rippleProgress
    }

}

abstract class RuleTreeIconNode(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    padding: Float,
    level: Float,
    backgroundColor: Int,
    @get:DrawableRes val drawableResId: Int?,
    isVisible: Boolean = true,
    scaleWidth: Float,
) : RuleTreeNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    padding = padding,
    level = level,
    isVisible = isVisible,
    backgroundColor = backgroundColor,
    scaleWidth = scaleWidth
)

open class RuleTreeTextNode(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    padding: Float,
    level: Float,
    backgroundColor: Int,
    isClickable: Boolean,
    val text: String,
) : RuleTreeNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    padding = padding,
    level = level,
    backgroundColor = backgroundColor,
    isClickable = isClickable,
) {
    override fun getPoints(nodes: Map<InstanceId, RuleTreeNode>): FloatArray = points

    override fun copy(): RuleTreeNode = RuleTreeTextNode(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
        padding = padding,
        level = level,
        backgroundColor = backgroundColor,
        isClickable = isClickable,
        text = text
    ).apply {
        this.x = this@RuleTreeTextNode.x
        this.y = this@RuleTreeTextNode.y
        this.scaleWidth = this@RuleTreeTextNode.scaleWidth
        this.scaleHeight = this@RuleTreeTextNode.scaleHeight
        this.scaleLevel = this@RuleTreeTextNode.scaleLevel
        this.backgroundColor = this@RuleTreeTextNode.backgroundColor
        this.alpha = this@RuleTreeTextNode.alpha
        this.localPressedX = this@RuleTreeTextNode.localPressedX
        this.localPressedY = this@RuleTreeTextNode.localPressedY
        this.isPressed = this@RuleTreeTextNode.isPressed
        this.rippleProgress = this@RuleTreeTextNode.rippleProgress
        this.isVisible = this@RuleTreeTextNode.isVisible
    }
}

class AddLeftButton(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    padding: Float,
    level: Float,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleWidth: Float,
) : RuleTreeIconNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    padding = padding,
    level = level,
    drawableResId = R.drawable.plus,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleWidth = scaleWidth
) {

    override fun getPoints(nodes: Map<InstanceId, RuleTreeNode>): FloatArray  = points

    override fun copy(): RuleTreeNode = AddLeftButton(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
        padding = padding,
        level = level,
        backgroundColor = backgroundColor,
        isVisible = isVisible,
        scaleWidth = scaleWidth
    ).apply {
        this.x = this@AddLeftButton.x
        this.y = this@AddLeftButton.y
        this.scaleWidth = this@AddLeftButton.scaleWidth
        this.scaleHeight = this@AddLeftButton.scaleHeight
        this.scaleLevel = this@AddLeftButton.scaleLevel
        this.backgroundColor = this@AddLeftButton.backgroundColor
        this.alpha = this@AddLeftButton.alpha
        this.localPressedX = this@AddLeftButton.localPressedX
        this.localPressedY = this@AddLeftButton.localPressedY
        this.isPressed = this@AddLeftButton.isPressed
        this.rippleProgress = this@AddLeftButton.rippleProgress
        this.isVisible = this@AddLeftButton.isVisible
    }

}

open class AddRightButton(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    padding: Float,
    level: Float,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleWidth: Float
) : RuleTreeIconNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    padding = padding,
    level = level,
    drawableResId = R.drawable.plus,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleWidth = scaleWidth
) {

    override fun getPoints(nodes: Map<InstanceId, RuleTreeNode>): FloatArray  = points

    override fun copy(): RuleTreeNode = AddRightButton(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
        padding = padding,
        level = level,
        backgroundColor = backgroundColor,
        isVisible = isVisible,
        scaleWidth = scaleWidth
    ).apply {
        this.x = this@AddRightButton.x
        this.y = this@AddRightButton.y
        this.scaleWidth = this@AddRightButton.scaleWidth
        this.scaleHeight = this@AddRightButton.scaleHeight
        this.scaleLevel = this@AddRightButton.scaleLevel
        this.backgroundColor = this@AddRightButton.backgroundColor
        this.alpha = this@AddRightButton.alpha
        this.localPressedX = this@AddRightButton.localPressedX
        this.localPressedY = this@AddRightButton.localPressedY
        this.isPressed = this@AddRightButton.isPressed
        this.rippleProgress = this@AddRightButton.rippleProgress
        this.isVisible = this@AddRightButton.isVisible
    }

}

class RootAddRightButton(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    padding: Float,
    level: Float,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleWidth: Float
) : AddRightButton(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    padding = padding,
    level = level,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleWidth = scaleWidth
)

class ActionNodeAddRightButton(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    padding: Float,
    level: Float,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleWidth: Float
) : AddRightButton(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    padding = padding,
    level = level,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleWidth = scaleWidth
)

class ThenBranchAddRightButton(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    padding: Float,
    level: Float,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleWidth: Float
) : AddRightButton(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    padding = padding,
    level = level,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleWidth = scaleWidth
)

class ElseBranchAddRightButton(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    padding: Float,
    level: Float,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleWidth: Float
) : AddRightButton(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    padding = padding,
    level = level,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleWidth = scaleWidth
)

class EditButton(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    padding: Float,
    level: Float,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleWidth: Float
) : RuleTreeIconNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    padding = padding,
    level = level,
    drawableResId = R.drawable.edit,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleWidth = scaleWidth
) {

    override fun getPoints(nodes: Map<InstanceId, RuleTreeNode>): FloatArray  = points

    override fun copy(): RuleTreeNode = EditButton(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
        padding = padding,
        level = level,
        backgroundColor = backgroundColor,
        isVisible = isVisible,
        scaleWidth = scaleWidth
    ).apply {
        this.x = this@EditButton.x
        this.y = this@EditButton.y
        this.scaleWidth = this@EditButton.scaleWidth
        this.scaleHeight = this@EditButton.scaleHeight
        this.scaleLevel = this@EditButton.scaleLevel
        this.backgroundColor = this@EditButton.backgroundColor
        this.alpha = this@EditButton.alpha
        this.localPressedX = this@EditButton.localPressedX
        this.localPressedY = this@EditButton.localPressedY
        this.isPressed = this@EditButton.isPressed
        this.rippleProgress = this@EditButton.rippleProgress
        this.isVisible = this@EditButton.isVisible
    }

}

class DeleteButton(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    padding: Float,
    level: Float,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleWidth: Float
) : RuleTreeIconNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    padding = padding,
    level = level,
    drawableResId = R.drawable.trash,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleWidth = scaleWidth
) {

    override fun getPoints(nodes: Map<InstanceId, RuleTreeNode>): FloatArray  = points

    override fun copy(): RuleTreeNode = DeleteButton(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
        padding = padding,
        level = level,
        backgroundColor = backgroundColor,
        isVisible = isVisible,
        scaleWidth = scaleWidth
    ).apply {
        this.x = this@DeleteButton.x
        this.y = this@DeleteButton.y
        this.scaleWidth = this@DeleteButton.scaleWidth
        this.scaleHeight = this@DeleteButton.scaleHeight
        this.scaleLevel = this@DeleteButton.scaleLevel
        this.backgroundColor = this@DeleteButton.backgroundColor
        this.alpha = this@DeleteButton.alpha
        this.localPressedX = this@DeleteButton.localPressedX
        this.localPressedY = this@DeleteButton.localPressedY
        this.isPressed = this@DeleteButton.isPressed
        this.rippleProgress = this@DeleteButton.rippleProgress
        this.isVisible = this@DeleteButton.isVisible
    }

}

class Space(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    padding: Float,
    level: Float,
    isVisible: Boolean,
    scaleWidth: Float,
) : RuleTreeNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    padding = padding,
    level = level,
    isClickable = false,
    isVisible = isVisible,
    scaleWidth = scaleWidth
) {

    override fun getPoints(nodes: Map<InstanceId, RuleTreeNode>): FloatArray = points

    override fun copy(): RuleTreeNode = Space(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
        padding = padding,
        level = level,
        isVisible = isVisible,
        scaleWidth = scaleWidth
    ).apply {
        this.x = this@Space.x
        this.y = this@Space.y
        this.scaleWidth = this@Space.scaleWidth
        this.scaleHeight = this@Space.scaleHeight
        this.scaleLevel = this@Space.scaleLevel
        this.backgroundColor = this@Space.backgroundColor
        this.alpha = this@Space.alpha
        this.localPressedX = this@Space.localPressedX
        this.localPressedY = this@Space.localPressedY
        this.isPressed = this@Space.isPressed
        this.rippleProgress = this@Space.rippleProgress
        this.isVisible = this@Space.isVisible
    }

}


class Condition(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
    padding: Float,
    level: Float,
    text: String,
    backgroundColor: Int,
    isClickable: Boolean = true,

    val prefixId: InstanceId,
    val thenBranchRootId: InstanceId,
    val elseBranchRootId: InstanceId
) : RuleTreeTextNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    padding = padding,
    level = level,
    text = text,
    backgroundColor = backgroundColor,
    isClickable = isClickable
) {

    override val points = FloatArray(24)

    override fun getPoints(nodes: Map<InstanceId, RuleTreeNode>): FloatArray {
        val prefix = nodes[prefixId]!!
        val condition = nodes[this.instanceId]!!
        val thenBranchRoot = nodes[thenBranchRootId]!!
        val elseBranchRoot = nodes[elseBranchRootId]!!

        points[0] = prefix.x
        points[1] = prefix.y

        points[2] = thenBranchRoot.x + thenBranchRoot.scaledWidth
        points[3] = thenBranchRoot.y

        points[4] = thenBranchRoot.x + thenBranchRoot.scaledWidth
        points[5] = thenBranchRoot.y + thenBranchRoot.scaledHeight

        points[6] = thenBranchRoot.x
        points[7] = thenBranchRoot.y + thenBranchRoot.scaledHeight

        points[8] = elseBranchRoot.x
        points[9] = elseBranchRoot.y

        points[10] = elseBranchRoot.x + elseBranchRoot.scaledWidth
        points[11] = elseBranchRoot.y

        points[12] = elseBranchRoot.x + elseBranchRoot.scaledWidth
        points[13] = elseBranchRoot.y + elseBranchRoot.scaledHeight

        points[14] = elseBranchRoot.x
        points[15] = elseBranchRoot.y + elseBranchRoot.scaledHeight

        val scaleFactor = condition.getDistanceScaling(to = elseBranchRoot)
        points[16] = condition.x + condition.scaledWidth * (scaleFactor)
        points[17] = elseBranchRoot.y + elseBranchRoot.scaledHeight

        points[18] = condition.x
        points[19] = condition.y + condition.scaledHeight

        points[20] = prefix.x
        points[21] = prefix.y + prefix.scaledHeight

        points[22] = prefix.x
        points[23] = prefix.y

        return points
    }

    override fun copy(): RuleTreeNode = Condition(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
        padding = padding,
        level = level,

        text = text,
        backgroundColor = backgroundColor,

        prefixId = prefixId,
        thenBranchRootId = thenBranchRootId,
        elseBranchRootId = elseBranchRootId
    ).apply {
        this.x = this@Condition.x
        this.y = this@Condition.y
        this.scaleWidth = this@Condition.scaleWidth
        this.scaleHeight = this@Condition.scaleHeight
        this.scaleLevel = this@Condition.scaleLevel
        this.backgroundColor = this@Condition.backgroundColor
        this.alpha = this@Condition.alpha
        this.localPressedX = this@Condition.localPressedX
        this.localPressedY = this@Condition.localPressedY
        this.isPressed = this@Condition.isPressed
        this.rippleProgress = this@Condition.rippleProgress
        this.isVisible = this@Condition.isVisible
    }
}