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
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Shader
import androidx.annotation.ColorInt
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withClip
import androidx.core.graphics.withMatrix
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.RuleTree
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.AddLeftButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.AddRightButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.ConditionNodeBody
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.InstanceId
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeIconNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.Space
import kotlin.math.max

class RuleTreeViewColorMask(
    @field:ColorInt var rippleColor: Int
) {

    private val projMat = Matrix()

    private val rectF = RectF()
    private val rectFPaint = Paint().apply {
    }

    private val path = Path()
    private val pathPaint = Paint().apply {
        isAntiAlias = true
    }

    private var mask: Bitmap? = null
    private var canvas: Canvas? = null
    private var _shader: BitmapShader? = null
    val shader: BitmapShader?
        get() = _shader

    fun resize(w: Int, h: Int) {
        mask?.recycle()

        val bitmap = createBitmap(w, h)
        mask = bitmap
        canvas = Canvas(bitmap)

        _shader = BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
    }

    fun buildMask(tree: RuleTree, treeProjMat: Matrix) {
        // Clear the canvas
        canvas?.drawColor(Color.WHITE, PorterDuff.Mode.CLEAR)

        // Apply projection matrix to the Canvas.
        // screen = projMat * local
        canvas?.withMatrix(treeProjMat) {
            tree.tree.iterator().buildColorBitmask(tree.lookup, this)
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

    private fun Iterator<RuleTreeNode?>.buildColorBitmask(nodes: Map<InstanceId, RuleTreeNode>, canvas: Canvas) {
        if (!hasNext()) return
        val node = next() ?: return

        if (node is Space) {
            buildColorBitmask(nodes, canvas)
            return
        }

        if (!node.params.isVisible || node.params.backgroundColor == Color.TRANSPARENT) {
            buildColorBitmask(nodes, canvas)
            return
        }

        val points = node.getPoints(nodes)
        val bounds = node.computeBounds(points)
        rectF.set(
            bounds.left - 0.5f, bounds.top - 0.5f,
            bounds.right + 0.5f, bounds.bottom + 0.5f
        )

        when (node) {
            is RuleTreeIconNode -> {
                val r = node.scaledHeight / 2f
                val radii = floatArrayOf(
                    0f, 0f, // Top-left corner (x-radius, y-radius)
                    0f, 0f, // Top-right corner (x-radius, y-radius)
                    0f, 0f, // Bottom-right corner (x-radius, y-radius)
                    0f, 0f  // Bottom-left corner (x-radius, y-radius)
                )

                path.reset()
                when (node) {
                    is AddRightButton -> {
                        radii[2] = r; radii[3] = r; radii[4] = r; radii[5] = r
                    }

                    is AddLeftButton -> {
                        radii[0] = r; radii[1] = r; radii[6] = r; radii[7] = r
                    }

                    else -> {}
                }
                path.addRoundRect(rectF, radii, Path.Direction.CW)
                path.close()

                val disableBlend = PorterDuffXfermode(PorterDuff.Mode.SRC)
                pathPaint.xfermode = disableBlend
                val color = ColorUtils.setAlphaComponent(node.params.backgroundColor, node.getAlpha())
                pathPaint.colorFilter = PorterDuffColorFilter(color, PorterDuff.Mode.SRC)
                canvas.drawPath(path, pathPaint)
                pathPaint.xfermode = null

                if (node.params.isPressed) {
                    canvas.withClip(path) {
                        node.drawRippleEffect()
                    }
                }


            }

            else -> {
                val disableBlend = PorterDuffXfermode(PorterDuff.Mode.SRC)
                rectFPaint.xfermode = disableBlend
                val color = ColorUtils.setAlphaComponent(node.params.backgroundColor, node.getAlpha())
                rectFPaint.colorFilter = PorterDuffColorFilter(color, PorterDuff.Mode.SRC)
                canvas.drawRect(rectF, rectFPaint)
                rectFPaint.xfermode = null

                if (node.params.isPressed) {
                    canvas.withClip(rectF) {
                        node.drawRippleEffect()
                    }
                }
            }

        }


        if (node is ConditionNodeBody) {
            buildColorBitmask(nodes, canvas)
            buildColorBitmask(nodes, canvas)
            return
        }

        buildColorBitmask(nodes, canvas)
    }

    private fun RuleTreeNode.drawRippleEffect() {
        rectFPaint.colorFilter = null
        rectFPaint.color = rippleColor

        val radius = max(rectF.width(), rectF.height()) * params.rippleProgress
        canvas?.drawCircle(
            if (params.localPressedX != 0f) params.x + params.localPressedX else rectF.centerX(),
            if (params.localPressedX != 0f) params.y + params.localPressedY else rectF.centerY(),
            radius,
            rectFPaint
        )
    }

}