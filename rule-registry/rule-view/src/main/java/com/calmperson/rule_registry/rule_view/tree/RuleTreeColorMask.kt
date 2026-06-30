package com.calmperson.rule_registry.rule_view.tree

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.drawable.GradientDrawable
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withClip
import androidx.core.graphics.withMatrix
import com.calmperson.rule_registry.rule_view.ColorManager
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode.Companion.unpackDomainId
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.*
import kotlin.math.max

internal class RuleTreeColorMask(
    private val colorManager: ColorManager,
    private val treePaint: Paint
) {

    private val invalidNodeGradient = GradientDrawable(
        GradientDrawable.Orientation.LEFT_RIGHT,
        intArrayOf(colorManager.error, Color.TRANSPARENT)
    )

    private val disableBlendMode = PorterDuffXfermode(PorterDuff.Mode.SRC)

    private val cornerRadii = floatArrayOf(
        0f, 0f, // Top-left corner (x-radius, y-radius)
        0f, 0f, // Top-right corner (x-radius, y-radius)
        0f, 0f, // Bottom-right corner (x-radius, y-radius)
        0f, 0f  // Bottom-left corner (x-radius, y-radius)
    )

    private val projMat = Matrix()

    private val rectF = RectF()
    private val rectFPaint = Paint()

    private val path = Path()
    private val pathPaint = Paint().apply {
        isAntiAlias = true
    }

    private var mask: Bitmap? = null
    private var canvas: Canvas? = null
    private var shader: BitmapShader? = null

    fun resize(w: Int, h: Int) {
        mask?.recycle()

        val bitmap = createBitmap(w, h)
        mask = bitmap
        canvas = Canvas(bitmap)

        shader = BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        treePaint.setShader(shader)
    }

    fun buildMask(ruleTree: RuleTree, treeProjMat: Matrix) {
        // Clear the canvas
        canvas?.drawColor(Color.WHITE, PorterDuff.Mode.CLEAR)

        // Apply projection matrix to the Canvas.
        // screen = projMat * local
        canvas?.withMatrix(treeProjMat) {
            ruleTree.buildColorBitmask(this)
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

    private fun RuleTree.buildColorBitmask(canvas: Canvas) {
        val size = nodes.size

        var i = 0
        while (i < size) {
            val node = nodes[i++]

            if (!node.hasBackgroundColor || !node.isVisible) continue

            val backgroundSeed = node.unpackDomainId()
            val backgroundColor = colorManager.getBackgroundColor(node.type, backgroundSeed)

            val bounds = node.bounds()
            rectF.set(
                bounds.left - 0.5f, bounds.top - 0.5f,
                bounds.right + 0.5f, bounds.bottom + 0.5f
            )

            when (node.type) {
                is IconNode -> {
                    val r = node.scaledHeight / 2f

                    path.rewind()
                    when (node.type) {
                        is AddRightIconButton -> {
                            cornerRadii[2] = r; cornerRadii[3] = r; cornerRadii[4] = r; cornerRadii[5] = r
                            cornerRadii[0] = 0f; cornerRadii[1] = 0f; cornerRadii[6] = 0f; cornerRadii[7] = 0f
                        }

                        is AddLeftIconButton -> {
                            cornerRadii[0] = r; cornerRadii[1] = r; cornerRadii[6] = r; cornerRadii[7] = r
                            cornerRadii[2] = 0f; cornerRadii[3] = 0f; cornerRadii[4] = 0f; cornerRadii[5] = 0f
                        }

                        else -> {
                            cornerRadii[0] = 0f; cornerRadii[1] = 0f; cornerRadii[2] = 0f; cornerRadii[3] = 0f
                            cornerRadii[4] = 0f; cornerRadii[5] = 0f; cornerRadii[6] = 0f; cornerRadii[7] = 0f
                        }
                    }
                    path.addRoundRect(rectF, cornerRadii, Path.Direction.CW)
                    path.close()

                    pathPaint.xfermode = disableBlendMode
                    pathPaint.color = ColorUtils.setAlphaComponent(backgroundColor, node.getAlphaAsInt())
                    canvas.drawPath(path, pathPaint)
                    pathPaint.xfermode = null

                    if (node.isPressed) {
                        canvas.withClip(path) {
                            node.drawRippleEffect()
                        }
                    }

                }

                else -> {
                    rectFPaint.xfermode = disableBlendMode
                    rectFPaint.color = ColorUtils.setAlphaComponent(backgroundColor, node.getAlphaAsInt())
                    canvas.drawRect(rectF, rectFPaint)
                    rectFPaint.xfermode = null

                    if (node.isPressed) {
                        canvas.withClip(rectF) {
                            node.drawRippleEffect()
                        }
                    }

                    if (!node.isValid) {
                        invalidNodeGradient.setBounds(
                            bounds.left.toInt() - 1, bounds.top.toInt() - 1,
                            bounds.right.toInt() + 1, bounds.bottom.toInt() + 1
                        )
                        invalidNodeGradient.draw(canvas)
                    }
                }

            }

        }
    }

    private fun RuleTreeNode.drawRippleEffect() {
        rectFPaint.color = colorManager.rippleColor

        val radius = max(rectF.width(), rectF.height()) * rippleProgress
        canvas?.drawCircle(
            if (localPressedX != 0f) x + localPressedX else rectF.centerX(),
            if (localPressedX != 0f) y + localPressedY else rectF.centerY(),
            radius,
            rectFPaint
        )
    }

}