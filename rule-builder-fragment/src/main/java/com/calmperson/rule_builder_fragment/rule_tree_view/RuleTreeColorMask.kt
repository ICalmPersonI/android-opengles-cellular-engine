package com.calmperson.rule_builder_fragment.rule_tree_view

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RectF
import android.graphics.Shader
import androidx.annotation.ColorInt
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withClip
import androidx.core.graphics.withMatrix
import kotlin.math.max
import kotlin.math.min

class RuleTreeColorMask(
    @field:ColorInt var rippleColor: Int,
    @field:ColorInt var defaultColor: Int,
) {

    private val projMat = Matrix()
    private val nodeRectF = RectF()
    private val nodeRectFPaint = Paint().apply {
    }
    private var iconNodePaint = Paint().apply {
        isAntiAlias = true
    }
    private val iconNodePath = Path()

    private var mask: Bitmap? = null
    private var canvas: Canvas? = null
    private var _shader: BitmapShader? = null
    val shader: BitmapShader?
        get() = _shader

    fun onSizeChanged(w: Int, h: Int) {
        mask?.recycle()

        val bitmap = createBitmap(w, h)
        mask = bitmap
        canvas = Canvas(bitmap)

        _shader = BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
    }

    fun buildMask(root: RuleTreeNode, treeProjMat: Matrix) {
        canvas?.drawColor(Color.TRANSPARENT, PorterDuff.Mode.CLEAR)
        canvas?.drawColor(defaultColor)

        // Apply projection matrix to the Canvas.
        // screen = projMat * local
        canvas?.withMatrix(treeProjMat) {
            buildColorBitmask(root, this)
        }

        // IMPORTANT:
        // Canvas has already transformed geometry using projMat (local -> screen).
        // However, the Shader operates in screen space by default and has no knowledge
        // of this transformation.
        //
        // To correctly map the shader texture to the transformed geometry, we must
        // convert screen coordinates back to local coordinates:
        //
        // local = inverse(projMat) * screen
        //
        // Without this, the same transform would be applied twice (once by Canvas,
        // once by Shader), resulting in incorrect scaling/translation.
        treeProjMat.invert(projMat)

        // Apply the inverse matrix to the shader.
        // This makes the shader sample texture in local space, keeping it aligned
        // with the transformed geometry.
        shader?.setLocalMatrix(projMat)
    }

    private fun buildColorBitmask(node: RuleTreeNode?, canvas: Canvas) {
        if (node == null) return

        if (node is RuleTreeNodeGroup) {
            buildColorBitmask(node.subTree, canvas)
            return
        }

        if (!node.isVisible) {
            buildColorBitmask(node.next, canvas)
            return
        }

        val bounds = node.bounds

        var left = Float.MAX_VALUE
        var top = Float.MAX_VALUE
        var right = Float.MIN_VALUE
        var bottom = Float.MIN_VALUE

        for (i in 0 until bounds.size - 1 step 2) {
            val x = bounds[i]
            val y = bounds[i + 1]
            left = min(left, x)
            top = min(top, y)
            right = max(right, x)
            bottom = max(bottom, y)
        }

        nodeRectF.set(left - 0.5f, top - 0.5f, right + 0.5f, bottom + 0.5f)

        nodeRectFPaint.colorFilter = PorterDuffColorFilter(node.backgroundColor, PorterDuff.Mode.SRC)


        fun drawRippleEffect() {
            nodeRectFPaint.colorFilter = null
            nodeRectFPaint.color = rippleColor

            val radius = max(nodeRectF.width(), nodeRectF.height()) * node.rippleProgress
            canvas.drawCircle(
                node.pressedX ?: nodeRectF.centerX(),
                node.pressedY ?: nodeRectF.centerY(),
                radius,
                nodeRectFPaint
            )
        }

        when (node) {
            is RuleTreeIconNode -> {
                val r = node.height / 2f
                val radii = floatArrayOf(
                    0f, 0f,
                    0f, 0f,
                    0f, 0f,
                    0f, 0f
                )

                iconNodePaint.color = node.backgroundColor
                iconNodePath.reset()
                when (node) {
                    is AddRight -> {
                        radii[2] = r; radii[3] = r; radii[4] = r; radii[5] = r
                        iconNodePath.addRoundRect(nodeRectF, radii, Path.Direction.CW)
                    }

                    is AddLeft -> {
                        iconNodePath.reset()
                        radii[0] = r; radii[1] = r; radii[6] = r; radii[7] = r
                        iconNodePath.addRoundRect(nodeRectF, radii, Path.Direction.CW)
                    }

                    else -> {
                        iconNodePath.addRect(nodeRectF, Path.Direction.CW)
                    }

                }
                iconNodePath.close()
                canvas.drawPath(iconNodePath, iconNodePaint)

                if (node.isPressed) {
                    canvas.withClip(iconNodePath) {
                        drawRippleEffect()
                    }
                }

            }

            else -> {
                canvas.drawRect(nodeRectF, nodeRectFPaint)

                if (node.isPressed) {
                    canvas.withClip(nodeRectF) {
                        drawRippleEffect()
                    }
                }
            }
        }

        if (node is RuleTreeConditionNodeGroup.Body.Condition) {
            buildColorBitmask(node.thenBranch, canvas)
            buildColorBitmask(node.elseBranch, canvas)
            return
        }

        buildColorBitmask(node.next, canvas)
    }

}