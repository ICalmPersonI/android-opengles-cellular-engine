package com.calmperson.rule_builder_fragment.rule_tree_view.tree.node

import android.graphics.Color
import androidx.annotation.DrawableRes
import com.calmperson.rule_builder_fragment.R
import java.util.UUID
import kotlin.math.exp

@JvmInline
value class DomainId(val value: UUID)

@JvmInline
value class InstanceId(val value: UUID)

sealed class RuleTreeNode(
    val domainId: DomainId,
    val instanceId: InstanceId,
    var level: Int,
    protected val baseWidth: Float,
    protected val baseHeight: Float,
    val isClickable: Boolean = true,
    var x: Float = 0f,
    var y: Float = 0f,
    var scaleWidth: Float = 1f,
    var scaleHeight: Float = 1f,
    var scaleOffsetX: Float = 1f,
    var scaleOffsetY: Float = 1f,
    var backgroundColor: Int = Color.TRANSPARENT,
    var alpha: Float = 1f,
    var localPressedX: Float? = null,
    var localPressedY: Float? = null,
    var isVisible: Boolean = true,
    var isPressed: Boolean = false,
    var rippleProgress: Float = 0f,
) {

    val centerX: Float
        get() = x + baseWidth / 2f

    val centerY: Float
        get() = y + baseHeight / 2f

    fun getWidth(): Float = baseWidth * scaleWidth
    fun getHeight(): Float = baseHeight * scaleHeight


    open val bounds = FloatArray(8)


    override fun hashCode(): Int {
        var result = level
        result = 31 * result + domainId.hashCode()
        return result
    }

    abstract fun getBounds(nodes: Map<InstanceId, RuleTreeNode>): FloatArray
    abstract fun copy(): RuleTreeNode

    fun getDistanceScaling(to: RuleTreeNode): Float {
        val d = to.level - this.level
        val k = 0.1f
        return exp(-k * d)
    }

    fun applyTo(node: RuleTreeNode) {
        //node.x = this.x
        //node.y = this.y
        node.scaleWidth = this.scaleWidth
        node.scaleHeight = this.scaleHeight
        node.scaleOffsetX = this.scaleOffsetX
        node.scaleOffsetY = this.scaleOffsetY
        node.backgroundColor = this.backgroundColor
        node.alpha = this.alpha
        node.localPressedX = this.localPressedX
        node.localPressedY = this.localPressedY
        node.isVisible = this.isVisible
        node.isPressed = this.isPressed
        node.rippleProgress = this.rippleProgress
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as RuleTreeNode

        if (level != other.level) return false
        if (baseWidth != other.baseWidth) return false
        if (baseHeight != other.baseHeight) return false
        if (isClickable != other.isClickable) return false
        if (x != other.x) return false
        if (y != other.y) return false
        if (scaleWidth != other.scaleWidth) return false
        if (scaleHeight != other.scaleHeight) return false
        if (scaleOffsetX != other.scaleOffsetX) return false
        if (scaleOffsetY != other.scaleOffsetY) return false
        if (backgroundColor != other.backgroundColor) return false
        if (alpha != other.alpha) return false
        if (localPressedX != other.localPressedX) return false
        if (localPressedY != other.localPressedY) return false
        if (isVisible != other.isVisible) return false
        if (isPressed != other.isPressed) return false
        if (rippleProgress != other.rippleProgress) return false
        if (domainId != other.domainId) return false
        if (instanceId != other.instanceId) return false
        if (!bounds.contentEquals(other.bounds)) return false
        if (centerX != other.centerX) return false
        if (centerY != other.centerY) return false

        return true
    }

}

abstract class RuleTreeIconNode(
    domainId: DomainId,
    instanceId: InstanceId,
    level: Int,
    width: Float,
    height: Float,
    backgroundColor: Int,
    @get:DrawableRes val drawableResId: Int?,
    scaleX: Float = 1f,
    scaleY: Float = 1f,
    isVisible: Boolean = true
) : RuleTreeNode(
    domainId = domainId,
    instanceId = instanceId,
    level = level,
    baseWidth = width,
    baseHeight = height,
    scaleWidth = scaleX,
    scaleHeight = scaleY,
    isVisible = isVisible,
    backgroundColor = backgroundColor
)

open class RuleTreeTextNode(
    domainId: DomainId,
    instanceId: InstanceId,
    level: Int,
    width: Float,
    height: Float,
    backgroundColor: Int,
    isClickable: Boolean,
    val text: String,
) : RuleTreeNode(
    domainId = domainId,
    instanceId = instanceId,
    level = level,
    baseWidth = width,
    baseHeight = height,
    backgroundColor = backgroundColor,
    isClickable = isClickable,
) {
    override fun getBounds(nodes: Map<InstanceId, RuleTreeNode>): FloatArray = bounds

    override fun copy(): RuleTreeNode = RuleTreeTextNode(
        domainId = domainId,
        instanceId = instanceId,
        level = level,
        width = baseWidth,
        height = baseHeight,
        backgroundColor = backgroundColor,
        isClickable = isClickable,
        text = text
    ).apply {
        this.x = this@RuleTreeTextNode.x
        this.y = this@RuleTreeTextNode.y
        this.scaleWidth = this@RuleTreeTextNode.scaleWidth
        this.scaleHeight = this@RuleTreeTextNode.scaleHeight
        this.scaleOffsetY = this@RuleTreeTextNode.scaleOffsetY
        this.scaleOffsetX = this@RuleTreeTextNode.scaleOffsetX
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
    level: Int,
    width: Float,
    height: Float,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleX: Float
) : RuleTreeIconNode(
    domainId = domainId,
    instanceId = instanceId,
    level = level,
    width = width,
    height = height,
    drawableResId = R.drawable.plus,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleX = scaleX
) {

    override fun getBounds(nodes: Map<InstanceId, RuleTreeNode>): FloatArray  = bounds

    override fun copy(): RuleTreeNode = AddLeftButton(
        domainId = domainId,
        instanceId = instanceId,
        level = level,
        width = baseWidth,
        height = baseHeight,
        backgroundColor = backgroundColor,
        isVisible = isVisible,
        scaleX = scaleWidth
    ).apply {
        this.x = this@AddLeftButton.x
        this.y = this@AddLeftButton.y
        this.scaleWidth = this@AddLeftButton.scaleWidth
        this.scaleHeight = this@AddLeftButton.scaleHeight
        this.scaleOffsetY = this@AddLeftButton.scaleOffsetY
        this.scaleOffsetX = this@AddLeftButton.scaleOffsetX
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
    level: Int,
    width: Float,
    height: Float,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleX: Float
) : RuleTreeIconNode(
    domainId = domainId,
    instanceId = instanceId,
    level = level,
    width = width,
    height = height,
    drawableResId = R.drawable.plus,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleX = scaleX
) {

    override fun getBounds(nodes: Map<InstanceId, RuleTreeNode>): FloatArray  = bounds

    override fun copy(): RuleTreeNode = AddRightButton(
        domainId = domainId,
        instanceId = instanceId,
        level = level,
        width = baseWidth,
        height = baseHeight,
        backgroundColor = backgroundColor,
        isVisible = isVisible,
        scaleX = scaleWidth
    ).apply {
        this.x = this@AddRightButton.x
        this.y = this@AddRightButton.y
        this.scaleWidth = this@AddRightButton.scaleWidth
        this.scaleHeight = this@AddRightButton.scaleHeight
        this.scaleOffsetY = this@AddRightButton.scaleOffsetY
        this.scaleOffsetX = this@AddRightButton.scaleOffsetX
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
    level: Int,
    width: Float,
    height: Float,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleX: Float
) : AddRightButton(
    domainId = domainId,
    instanceId = instanceId,
    level = level,
    width = width,
    height = height,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleX = scaleX
)

class ActionNodeAddRightButton(
    domainId: DomainId,
    instanceId: InstanceId,
    level: Int,
    width: Float,
    height: Float,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleX: Float
) : AddRightButton(
    domainId = domainId,
    instanceId = instanceId,
    level = level,
    width = width,
    height = height,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleX = scaleX
)

class ThenBranchAddRightButton(
    domainId: DomainId,
    instanceId: InstanceId,
    level: Int,
    width: Float,
    height: Float,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleX: Float
) : AddRightButton(
    domainId = domainId,
    instanceId = instanceId,
    level = level,
    width = width,
    height = height,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleX = scaleX
)

class ElseBranchAddRightButton(
    domainId: DomainId,
    instanceId: InstanceId,
    level: Int,
    width: Float,
    height: Float,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleX: Float
) : AddRightButton(
    domainId = domainId,
    instanceId = instanceId,
    level = level,
    width = width,
    height = height,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleX = scaleX
)

class EditButton(
    domainId: DomainId,
    instanceId: InstanceId,
    level: Int,
    width: Float,
    height: Float,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleX: Float
) : RuleTreeIconNode(
    domainId = domainId,
    instanceId = instanceId,
    level = level,
    width = width,
    height = height,
    drawableResId = R.drawable.edit,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleX = scaleX
) {

    override fun getBounds(nodes: Map<InstanceId, RuleTreeNode>): FloatArray  = bounds

    override fun copy(): RuleTreeNode = EditButton(
        domainId = domainId,
        instanceId = instanceId,
        level = level,
        width = baseWidth,
        height = baseHeight,
        backgroundColor = backgroundColor,
        isVisible = isVisible,
        scaleX = scaleWidth
    ).apply {
        this.x = this@EditButton.x
        this.y = this@EditButton.y
        this.scaleWidth = this@EditButton.scaleWidth
        this.scaleHeight = this@EditButton.scaleHeight
        this.scaleOffsetY = this@EditButton.scaleOffsetY
        this.scaleOffsetX = this@EditButton.scaleOffsetX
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
    level: Int,
    width: Float,
    height: Float,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleX: Float
) : RuleTreeIconNode(
    domainId = domainId,
    instanceId = instanceId,
    level = level,
    width = width,
    height = height,
    drawableResId = R.drawable.trash,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleX = scaleX
) {

    override fun getBounds(nodes: Map<InstanceId, RuleTreeNode>): FloatArray  = bounds

    override fun copy(): RuleTreeNode = DeleteButton(
        domainId = domainId,
        instanceId = instanceId,
        level = level,
        width = baseWidth,
        height = baseHeight,
        backgroundColor = backgroundColor,
        isVisible = isVisible,
        scaleX = scaleWidth
    ).apply {
        this.x = this@DeleteButton.x
        this.y = this@DeleteButton.y
        this.scaleWidth = this@DeleteButton.scaleWidth
        this.scaleHeight = this@DeleteButton.scaleHeight
        this.scaleOffsetY = this@DeleteButton.scaleOffsetY
        this.scaleOffsetX = this@DeleteButton.scaleOffsetX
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
    level: Int,
    width: Float,
    height: Float,
    isVisible: Boolean,
    scaleX: Float
) : RuleTreeNode(
    domainId = domainId,
    instanceId = instanceId,
    level = level,
    baseWidth = width,
    baseHeight = height,
    isClickable = false,
    isVisible = isVisible,
    scaleWidth = scaleX
) {

    override fun getBounds(nodes: Map<InstanceId, RuleTreeNode>): FloatArray = bounds

    override fun copy(): RuleTreeNode = Space(
        domainId = domainId,
        instanceId = instanceId,
        level = level,
        width = baseWidth,
        height = baseHeight,
        isVisible = isVisible,
        scaleX = scaleWidth
    ).apply {
        this.x = this@Space.x
        this.y = this@Space.y
        this.scaleWidth = this@Space.scaleWidth
        this.scaleHeight = this@Space.scaleHeight
        this.scaleOffsetY = this@Space.scaleOffsetY
        this.scaleOffsetX = this@Space.scaleOffsetX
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
    level: Int,
    width: Float,
    height: Float,
    text: String,
    backgroundColor: Int,
    isClickable: Boolean = true,

    val prefixId: InstanceId,
    val thenBranchRootId: InstanceId,
    val elseBranchRootId: InstanceId
) : RuleTreeTextNode(
    domainId = domainId,
    instanceId = instanceId,
    level = level,
    width = width,
    height = height,
    text = text,
    backgroundColor = backgroundColor,
    isClickable = isClickable
) {

    override val bounds = FloatArray(24)

    override fun getBounds(nodes: Map<InstanceId, RuleTreeNode>): FloatArray {
        val prefix = nodes[prefixId]!!
        val condition = nodes[this.instanceId]!!
        val thenBranchRoot = nodes[thenBranchRootId]!!
        val elseBranchRoot = nodes[elseBranchRootId]!!

        bounds[0] = prefix.x
        bounds[1] = prefix.y

        bounds[2] = thenBranchRoot.x + thenBranchRoot.getWidth()
        bounds[3] = thenBranchRoot.y

        bounds[4] = thenBranchRoot.x + thenBranchRoot.getWidth()
        bounds[5] = thenBranchRoot.y + thenBranchRoot.getHeight()

        bounds[6] = thenBranchRoot.x
        bounds[7] = thenBranchRoot.y + thenBranchRoot.getHeight()

        bounds[8] = elseBranchRoot.x
        bounds[9] = elseBranchRoot.y

        bounds[10] = elseBranchRoot.x + elseBranchRoot.getWidth()
        bounds[11] = elseBranchRoot.y

        bounds[12] = elseBranchRoot.x + elseBranchRoot.getWidth()
        bounds[13] = elseBranchRoot.y + elseBranchRoot.getHeight()

        bounds[14] = elseBranchRoot.x
        bounds[15] = elseBranchRoot.y + elseBranchRoot.getHeight()

        val scaleFactor = condition.getDistanceScaling(to = elseBranchRoot)
        bounds[16] = condition.x + condition.getWidth() * (scaleFactor)
        bounds[17] = elseBranchRoot.y + elseBranchRoot.getHeight()

        bounds[18] = condition.x
        bounds[19] = condition.y + condition.getHeight()

        bounds[20] = prefix.x
        bounds[21] = prefix.y + prefix.getHeight()

        bounds[22] = prefix.x
        bounds[23] = prefix.y

        return bounds
    }

    override fun copy(): RuleTreeNode = Condition(
        domainId = domainId,
        instanceId = instanceId,
        level = level,
        width = baseWidth,
        height = baseHeight,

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
        this.scaleOffsetY = this@Condition.scaleOffsetY
        this.scaleOffsetX = this@Condition.scaleOffsetX
        this.backgroundColor = this@Condition.backgroundColor
        this.alpha = this@Condition.alpha
        this.localPressedX = this@Condition.localPressedX
        this.localPressedY = this@Condition.localPressedY
        this.isPressed = this@Condition.isPressed
        this.rippleProgress = this@Condition.rippleProgress
        this.isVisible = this@Condition.isVisible
    }
}