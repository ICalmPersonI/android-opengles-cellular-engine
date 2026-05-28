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

    val width: Float,
    val height: Float,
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
    var localPressedX: Float? = null,
    var localPressedY: Float? = null,
    var rippleProgress: Float = 0f,
) {

    val centerX: Float
        get() = x + width / 2f
    val centerY: Float
        get() = y + height / 2f

    val scaledWidth: Float
        get() = width * scaleWidth
    val scaledHeight: Float
        get() = height * scaleHeight

    val scaledLevel: Float
        get() = level * scaleLevel

    open val bounds = FloatArray(8)

    abstract fun getBounds(nodes: Map<InstanceId, RuleTreeNode>): FloatArray
    abstract fun copy(): RuleTreeNode

    fun getDistanceScaling(to: RuleTreeNode): Float {
        val d = to.scaledLevel - this.scaledLevel
        val k = 0.1f
        return exp(-k * d)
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

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as RuleTreeNode

        if (level != other.level) return false
        if (isClickable != other.isClickable) return false
        if (x != other.x) return false
        if (y != other.y) return false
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

    override fun hashCode(): Int {
        var result = x.hashCode()
        result = 31 * result + y.hashCode()
        result = 31 * result + level.hashCode()
        result = 31 * result + width.hashCode()
        result = 31 * result + height.hashCode()
        result = 31 * result + isClickable.hashCode()
        result = 31 * result + backgroundColor
        result = 31 * result + alpha.hashCode()
        result = 31 * result + (localPressedX?.hashCode() ?: 0)
        result = 31 * result + (localPressedY?.hashCode() ?: 0)
        result = 31 * result + isVisible.hashCode()
        result = 31 * result + isPressed.hashCode()
        result = 31 * result + rippleProgress.hashCode()
        result = 31 * result + domainId.hashCode()
        result = 31 * result + instanceId.hashCode()
        result = 31 * result + bounds.contentHashCode()
        result = 31 * result + centerX.hashCode()
        result = 31 * result + centerY.hashCode()
        return result
    }

    override fun toString(): String {
        return "RuleTreeNode(domainId=$domainId, instanceId=$instanceId, x=$x, y=$y, level=$level, scaleWidth=$scaleWidth, scaleHeight=$scaleHeight, isClickable=$isClickable, backgroundColor=$backgroundColor, alpha=$alpha, localPressedX=$localPressedX, localPressedY=$localPressedY, isVisible=$isVisible, isPressed=$isPressed, rippleProgress=$rippleProgress, width=$width, height=$height, centerX=$centerX, centerY=$centerY, bounds=${bounds.contentToString()})"
    }

}

abstract class RuleTreeIconNode(
    domainId: DomainId,
    instanceId: InstanceId,
    width: Float,
    height: Float,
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
    level: Float,
    backgroundColor: Int,
    isClickable: Boolean,
    val text: String,
) : RuleTreeNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    level = level,
    backgroundColor = backgroundColor,
    isClickable = isClickable,
) {
    override fun getBounds(nodes: Map<InstanceId, RuleTreeNode>): FloatArray = bounds

    override fun copy(): RuleTreeNode = RuleTreeTextNode(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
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
    level: Float,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleWidth: Float,
) : RuleTreeIconNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    level = level,
    drawableResId = R.drawable.plus,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleWidth = scaleWidth
) {

    override fun getBounds(nodes: Map<InstanceId, RuleTreeNode>): FloatArray  = bounds

    override fun copy(): RuleTreeNode = AddLeftButton(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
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
    level: Float,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleWidth: Float
) : RuleTreeIconNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    level = level,
    drawableResId = R.drawable.plus,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleWidth = scaleWidth
) {

    override fun getBounds(nodes: Map<InstanceId, RuleTreeNode>): FloatArray  = bounds

    override fun copy(): RuleTreeNode = AddRightButton(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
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
    level: Float,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleWidth: Float
) : AddRightButton(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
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
    level: Float,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleWidth: Float
) : AddRightButton(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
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
    level: Float,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleWidth: Float
) : AddRightButton(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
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
    level: Float,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleWidth: Float
) : AddRightButton(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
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
    level: Float,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleWidth: Float
) : RuleTreeIconNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    level = level,
    drawableResId = R.drawable.edit,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleWidth = scaleWidth
) {

    override fun getBounds(nodes: Map<InstanceId, RuleTreeNode>): FloatArray  = bounds

    override fun copy(): RuleTreeNode = EditButton(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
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
    level: Float,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleWidth: Float
) : RuleTreeIconNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    level = level,
    drawableResId = R.drawable.trash,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleWidth = scaleWidth
) {

    override fun getBounds(nodes: Map<InstanceId, RuleTreeNode>): FloatArray  = bounds

    override fun copy(): RuleTreeNode = DeleteButton(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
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
    level: Float,
    isVisible: Boolean,
    scaleWidth: Float,
) : RuleTreeNode(
    domainId = domainId,
    instanceId = instanceId,
    width = width,
    height = height,
    level = level,
    isClickable = false,
    isVisible = isVisible,
    scaleWidth = scaleWidth
) {

    override fun getBounds(nodes: Map<InstanceId, RuleTreeNode>): FloatArray = bounds

    override fun copy(): RuleTreeNode = Space(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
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
    level = level,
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

        bounds[2] = thenBranchRoot.x + thenBranchRoot.width
        bounds[3] = thenBranchRoot.y

        bounds[4] = thenBranchRoot.x + thenBranchRoot.width
        bounds[5] = thenBranchRoot.y + thenBranchRoot.height

        bounds[6] = thenBranchRoot.x
        bounds[7] = thenBranchRoot.y + thenBranchRoot.height

        bounds[8] = elseBranchRoot.x
        bounds[9] = elseBranchRoot.y

        bounds[10] = elseBranchRoot.x + elseBranchRoot.width
        bounds[11] = elseBranchRoot.y

        bounds[12] = elseBranchRoot.x + elseBranchRoot.width
        bounds[13] = elseBranchRoot.y + elseBranchRoot.height

        bounds[14] = elseBranchRoot.x
        bounds[15] = elseBranchRoot.y + elseBranchRoot.height

        val scaleFactor = condition.getDistanceScaling(to = elseBranchRoot)
        bounds[16] = condition.x + condition.width * (scaleFactor)
        bounds[17] = elseBranchRoot.y + elseBranchRoot.height

        bounds[18] = condition.x
        bounds[19] = condition.y + condition.height

        bounds[20] = prefix.x
        bounds[21] = prefix.y + prefix.height

        bounds[22] = prefix.x
        bounds[23] = prefix.y

        return bounds
    }

    override fun copy(): RuleTreeNode = Condition(
        domainId = domainId,
        instanceId = instanceId,
        width = width,
        height = height,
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