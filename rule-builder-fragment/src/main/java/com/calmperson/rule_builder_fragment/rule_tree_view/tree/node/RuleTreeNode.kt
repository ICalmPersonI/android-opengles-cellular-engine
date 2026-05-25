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
    var depth: Int = 0,
    val isClickable: Boolean = true,
    var x: Float = 0f,
    var y: Float = 0f,
    var centerX: Float = 0f,
    var centerY: Float = 0f,
    var width: Float = 0f,
    var height: Float = 0f,
    var scaleX: Float = 1f,
    var scaleY: Float = 1f,
    var backgroundColor: Int = Color.TRANSPARENT,
    var alpha: Float = 1f,
    var localPressedX: Float? = null,
    var localPressedY: Float? = null,
    var isVisible: Boolean = true,
    var isPressed: Boolean = false,
    var rippleProgress: Float = 0f,
) {

    open val bounds = FloatArray(8)

    override fun equals(other: Any?): Boolean {
        if (other !is RuleTreeNode) return false
        return other.domainId == this.domainId
    }

    override fun hashCode(): Int {
        var result = depth
        result = 31 * result + domainId.hashCode()
        return result
    }

    abstract fun getBounds(nodes: Map<InstanceId, RuleTreeNode>): FloatArray
    abstract fun copy(): RuleTreeNode

    fun getDistanceScaling(to: RuleTreeNode): Float {
        val d = to.depth - this.depth
        val k = 0.1f
        return exp(-k * d)
    }

    fun applyTo(node: RuleTreeNode) {
        node.x = this.x
        node.y = this.y
        node.centerX = this.centerX
        node.centerY = this.centerY
        node.width = this.width
        node.height = this.height
        node.scaleX = this.scaleX
        node.scaleY = this.scaleY
        node.backgroundColor = this.backgroundColor
        node.alpha = this.alpha
        node.localPressedX = this.localPressedX
        node.localPressedY = this.localPressedY
        node.isPressed = this.isPressed
        node.rippleProgress = this.rippleProgress
        node.isVisible = this.isVisible
    }

}

abstract class RuleTreeIconNode(
    domainId: DomainId,
    instanceId: InstanceId,
    backgroundColor: Int,
    @get:DrawableRes val drawableResId: Int?,
    scaleX: Float = 1f,
    scaleY: Float = 1f,
    isVisible: Boolean = true
) : RuleTreeNode(
    domainId = domainId,
    instanceId = instanceId,
    width = 0f,
    height = 0f,
    scaleX = scaleX,
    scaleY = scaleY,
    isVisible = isVisible,
    backgroundColor = backgroundColor
)

open class RuleTreeTextNode(
    domainId: DomainId,
    instanceId: InstanceId,
    backgroundColor: Int,
    isClickable: Boolean,
    val text: String,
) : RuleTreeNode(
    domainId = domainId,
    instanceId = instanceId,
    backgroundColor = backgroundColor,
    isClickable = isClickable,
) {
    override fun getBounds(nodes: Map<InstanceId, RuleTreeNode>): FloatArray = bounds

    override fun copy(): RuleTreeNode = RuleTreeTextNode(domainId, instanceId, backgroundColor, isClickable, text).apply {
        this.x = this@RuleTreeTextNode.x
        this.y = this@RuleTreeTextNode.y
        this.centerX = this@RuleTreeTextNode.centerX
        this.centerY = this@RuleTreeTextNode.centerY
        this.width = this@RuleTreeTextNode.width
        this.height = this@RuleTreeTextNode.height
        this.scaleX = this@RuleTreeTextNode.scaleX
        this.scaleY = this@RuleTreeTextNode.scaleY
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
    backgroundColor: Int,
    isVisible: Boolean,
    scaleX: Float
) : RuleTreeIconNode(
    domainId = domainId,
    instanceId = instanceId,
    drawableResId = R.drawable.plus,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleX = scaleX
) {

    override fun getBounds(nodes: Map<InstanceId, RuleTreeNode>): FloatArray  = bounds

    override fun copy(): RuleTreeNode = AddLeftButton(domainId, instanceId, backgroundColor, isVisible, scaleX).apply {
        this.x = this@AddLeftButton.x
        this.y = this@AddLeftButton.y
        this.centerX = this@AddLeftButton.centerX
        this.centerY = this@AddLeftButton.centerY
        this.width = this@AddLeftButton.width
        this.height = this@AddLeftButton.height
        this.scaleX = this@AddLeftButton.scaleX
        this.scaleY = this@AddLeftButton.scaleY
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
    backgroundColor: Int,
    isVisible: Boolean,
    scaleX: Float
) : RuleTreeIconNode(
    domainId = domainId,
    instanceId = instanceId,
    drawableResId = R.drawable.plus,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleX = scaleX
) {

    override fun getBounds(nodes: Map<InstanceId, RuleTreeNode>): FloatArray  = bounds

    override fun copy(): RuleTreeNode = AddRightButton(domainId, instanceId, backgroundColor, isVisible, scaleX).apply {
        this.x = this@AddRightButton.x
        this.y = this@AddRightButton.y
        this.centerX = this@AddRightButton.centerX
        this.centerY = this@AddRightButton.centerY
        this.width = this@AddRightButton.width
        this.height = this@AddRightButton.height
        this.scaleX = this@AddRightButton.scaleX
        this.scaleY = this@AddRightButton.scaleY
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
    backgroundColor: Int,
    isVisible: Boolean,
    scaleX: Float
) : AddRightButton(
    domainId = domainId,
    instanceId = instanceId,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleX = scaleX
)

class ActionNodeAddRightButton(
    domainId: DomainId,
    instanceId: InstanceId,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleX: Float
) : AddRightButton(
    domainId = domainId,
    instanceId = instanceId,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleX = scaleX
)

class ThenBranchAddRightButton(
    domainId: DomainId,
    instanceId: InstanceId,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleX: Float
) : AddRightButton(
    domainId = domainId,
    instanceId = instanceId,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleX = scaleX
)

class ElseBranchAddRightButton(
    domainId: DomainId,
    instanceId: InstanceId,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleX: Float
) : AddRightButton(
    domainId = domainId,
    instanceId = instanceId,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleX = scaleX
)

class EditButton(
    domainId: DomainId,
    instanceId: InstanceId,
    backgroundColor: Int,
    isVisible: Boolean,
    scaleX: Float
) : RuleTreeIconNode(
    domainId = domainId,
    instanceId = instanceId,
    drawableResId = R.drawable.edit,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleX = scaleX
) {

    override fun getBounds(nodes: Map<InstanceId, RuleTreeNode>): FloatArray  = bounds

    override fun copy(): RuleTreeNode = EditButton(domainId, instanceId, backgroundColor, isVisible, scaleX).apply {
        this.x = this@EditButton.x
        this.y = this@EditButton.y
        this.centerX = this@EditButton.centerX
        this.centerY = this@EditButton.centerY
        this.width = this@EditButton.width
        this.height = this@EditButton.height
        this.scaleX = this@EditButton.scaleX
        this.scaleY = this@EditButton.scaleY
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
    backgroundColor: Int,
    isVisible: Boolean,
    scaleX: Float
) : RuleTreeIconNode(
    domainId = domainId,
    instanceId = instanceId,
    drawableResId = R.drawable.trash,
    backgroundColor = backgroundColor,
    isVisible = isVisible,
    scaleX = scaleX
) {

    override fun getBounds(nodes: Map<InstanceId, RuleTreeNode>): FloatArray  = bounds

    override fun copy(): RuleTreeNode = DeleteButton(domainId, instanceId, backgroundColor, isVisible, scaleX).apply {
        this.x = this@DeleteButton.x
        this.y = this@DeleteButton.y
        this.centerX = this@DeleteButton.centerX
        this.centerY = this@DeleteButton.centerY
        this.width = this@DeleteButton.width
        this.height = this@DeleteButton.height
        this.scaleX = this@DeleteButton.scaleX
        this.scaleY = this@DeleteButton.scaleY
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
    isVisible: Boolean,
    scaleX: Float
) : RuleTreeNode(
    domainId = domainId,
    instanceId = instanceId,
    isClickable = false,
    isVisible = isVisible,
    scaleX = scaleX
) {

    override fun getBounds(nodes: Map<InstanceId, RuleTreeNode>): FloatArray  = bounds

    override fun copy(): RuleTreeNode = Space(domainId, instanceId, isVisible, scaleX).apply {
        this.x = this@Space.x
        this.y = this@Space.y
        this.centerX = this@Space.centerX
        this.centerY = this@Space.centerY
        this.width = this@Space.width
        this.height = this@Space.height
        this.scaleX = this@Space.scaleX
        this.scaleY = this@Space.scaleY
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
    text: String,
    backgroundColor: Int,
    isClickable: Boolean = true,

    val prefixId: InstanceId,
    val thenBranchRootId: InstanceId,
    val elseBranchRootId: InstanceId
) : RuleTreeTextNode(
    domainId = domainId,
    instanceId = instanceId,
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
        text = text,
        backgroundColor = backgroundColor,

        prefixId = prefixId,
        thenBranchRootId = thenBranchRootId,
        elseBranchRootId = elseBranchRootId
    ).apply {
        this.x = this@Condition.x
        this.y = this@Condition.y
        this.centerX = this@Condition.centerX
        this.centerY = this@Condition.centerY
        this.width = this@Condition.width
        this.height = this@Condition.height
        this.scaleX = this@Condition.scaleX
        this.scaleY = this@Condition.scaleY
        this.backgroundColor = this@Condition.backgroundColor
        this.alpha = this@Condition.alpha
        this.localPressedX = this@Condition.localPressedX
        this.localPressedY = this@Condition.localPressedY
        this.isPressed = this@Condition.isPressed
        this.rippleProgress = this@Condition.rippleProgress
        this.isVisible = this@Condition.isVisible
    }
}