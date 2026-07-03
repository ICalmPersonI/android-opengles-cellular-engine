package com.calmperson.rule_registry.rule_view.tree.node

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import kotlin.Float
import kotlin.math.exp

/**
 * @param id Contains the domain ID in the upper 32 bits and the version in the lower 32 bits.
 */
internal open class RuleTreeNode(
    val id: Long,
    val index: Int,

    val type: RuleTreeNodeType,

    val level: Float,

    @get:StringRes val textResId: Int = NO_RES,
    val textArgs: Any? = null,
    var textWidth: Float = 0f,

    @get:StringRes val contentDescriptionResId: Int = NO_RES,
    val contentDescriptionArgs: Any? = null,

    @get:DrawableRes val drawableResId: Int = NO_RES,

    val hasBackgroundColor: Boolean = true,

    val isValid: Boolean = true,
    var scaleInvalidHighlightWidth: Float = 0f,
    var scaleInvalidHighlightHeight: Float = 0f,

    var width: Float = 0f,
    var height: Float = 0f,

    var x: Float = 0f,
    var y: Float = 0f,

    var padding: Float = 0f,

    var scaleWidth: Float = 1f,
    var scaleHeight: Float = 1f,
    var scaleLevel: Float = 1f,

    var alpha: Float = 1f,
    var isVisible: Boolean = true,

    var isClickable: Boolean = true,
    var localPressedX: Float = 0f,
    var localPressedY: Float = 0f,

    var isPressed: Boolean = false,
    var rippleProgress: Float = 0f,

    var isLeftRounded: Boolean = false,
    var isRightRounded: Boolean = false
) {

    companion object {
        const val NO_RES = -1

        fun packNodeId(domainId: Int, version: Int): Long {
            val upper = version.toLong() shl 32
            val lower = domainId.toLong() and 0xFFFFFFFFL
            return upper or lower
        }

        fun RuleTreeNode.unpackDomainId(): Int {
            return id.toInt()
        }

        fun RuleTreeNode.unpackVersion(): Int {
            return (id ushr 32).toInt()
        }

    }

    data class Bounds(var left: Float, var top: Float, var right: Float, var bottom: Float) {
        val width: Float
            get() = right - left
        val height: Float
            get() = bottom - top
    }

    protected val bounds: Bounds = Bounds(0f, 0f, 0f, 0f)

    val centerX: Float
        get() = x + (width + padding + padding) / 2f
    val centerY: Float
        get() = y + (height + padding + padding) / 2f

    val targetWidth: Float
        get() = (width + padding + padding) * scaleWidth
    val targetHeight: Float
        get() = (height + padding + padding) * scaleHeight

    val targetInvalidHighlightWidth: Float
        get() = (width + padding + padding) * scaleInvalidHighlightWidth
    val targetInvalidHighlightHeight: Float
        get() = (height + padding + padding) * scaleInvalidHighlightHeight

    val scaledLevel: Float
        get() = level * scaleLevel

    protected open val points = FloatArray(8)

    open fun points(): FloatArray {
        points[0] = x
        points[1] = y

        points[2] = x + targetWidth
        points[3] = y

        points[4] = x + targetWidth
        points[5] = y + targetHeight

        points[6] = x
        points[7] = y + targetHeight

        return points
    }

    open fun bounds(): Bounds {
        bounds.left = x
        bounds.top = y
        bounds.right = x + targetWidth
        bounds.bottom = y + targetHeight

        return bounds
    }

    open fun invalidHighlightBounds(): Bounds {
        bounds.left = x
        bounds.top = y
        bounds.right = x + targetInvalidHighlightWidth
        bounds.bottom = y + targetInvalidHighlightHeight

        return bounds
    }

    fun getAlphaAsInt(): Int = (alpha * 255f).toInt()

    fun setPressPoint(worldX: Float, worldY: Float) {
        localPressedX = worldX - x
        localPressedY = worldY - y
    }

    fun computeExponentialLevelWeightTo(to: RuleTreeNode): Float {
        val d = to.scaledLevel - this.scaledLevel
        val k = 0.1f
        return exp(-k * d)
    }

    fun levelRatioFrom(from: RuleTreeNode): Float {
        return if (level != 0f) from.level / level else 0f
    }

    open fun copy(): RuleTreeNode = RuleTreeNode(
        id = id,
        index = index,
        type = type,

        level = level,

        textResId = textResId,
        textArgs = textArgs,
        textWidth = textWidth,

        contentDescriptionResId = contentDescriptionResId,
        contentDescriptionArgs = contentDescriptionArgs,

        drawableResId = drawableResId,

        hasBackgroundColor = hasBackgroundColor,

        isValid = isValid,
        scaleInvalidHighlightHeight = scaleInvalidHighlightHeight,
        scaleInvalidHighlightWidth = scaleInvalidHighlightWidth,

        width = width,
        height = height,

        x = x,
        y = y,

        padding = padding,

        scaleWidth = scaleWidth,
        scaleHeight = scaleHeight,
        scaleLevel = scaleLevel,

        alpha = alpha,
        isVisible = isVisible,

        isClickable = isClickable,
        localPressedX = localPressedX,
        localPressedY = localPressedY,

        isPressed = isPressed,
        rippleProgress = rippleProgress,

        isLeftRounded = isLeftRounded,
        isRightRounded = isRightRounded
    )

}
