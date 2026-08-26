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
import kotlin.math.max
import kotlin.uuid.ExperimentalUuidApi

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

    @OptIn(ExperimentalUuidApi::class)
    private fun RuleTree.buildColorBitmask(canvas: Canvas) {
        val size = nodes.size

        var i = 0
        while (i < size) {
            val node = nodes[i++]

            if (!node.hasBackgroundColor || node.targetHeight == 0f || node.targetWidth == 0f) continue

            val backgroundSeed = node.id.toLongs { most, least -> most xor least }
            val backgroundColor = colorManager.getBackgroundColor(node.type, backgroundSeed)

            val bounds = node.bounds()
            rectF.set(
                bounds.left - 0.5f, bounds.top - 0.5f,
                bounds.right + 0.5f, bounds.bottom + 0.5f
            )

            if (node.isRightRounded || node.isLeftRounded) {
                path.rewind()
                node.determineRadii()
                path.addRoundRect(rectF, cornerRadii, Path.Direction.CW)
                path.close()

                canvas.drawPath(backgroundColor, node.getAlphaAsInt())

                node.drawInvalidHighlight(canvas)

                canvas.withClip(path) { node.drawRippleEffect(canvas) }
            } else {
                canvas.drawRectF(backgroundColor, node.getAlphaAsInt())

                node.drawInvalidHighlight(canvas)

                canvas.withClip(rectF) { node.drawRippleEffect(canvas) }
            }

        }
    }

    private fun Canvas.drawRectF(backgroundColor: Int, alpha: Int) {
        rectFPaint.xfermode = disableBlendMode
        rectFPaint.color = ColorUtils.setAlphaComponent(backgroundColor, alpha)
        this.drawRect(rectF, rectFPaint)
        rectFPaint.xfermode = null
    }

    private fun Canvas.drawPath(backgroundColor: Int, alpha: Int) {
        pathPaint.xfermode = disableBlendMode
        pathPaint.color = ColorUtils.setAlphaComponent(backgroundColor, alpha)
        this.drawPath(path, pathPaint)
        pathPaint.xfermode = null
    }

    private fun RuleTreeNode.drawInvalidHighlight(canvas: Canvas) {
        if (invalidHighlightProgress == 0f) return

        val bounds = invalidHighlightBounds()
        invalidNodeGradient.setBounds(
            bounds.left.toInt() - 1, bounds.top.toInt() - 1,
            bounds.right.toInt() + 1, bounds.bottom.toInt() + 1
        )
        invalidNodeGradient.draw(canvas)
    }

    private fun RuleTreeNode.drawRippleEffect(canvas: Canvas) {
        if (rippleProgress == 0f) return

        rectFPaint.color = colorManager.rippleColor

        val radius = max(rectF.width(), rectF.height()) * rippleProgress
        canvas.drawCircle(
            if (localPressedX != 0f) x + localPressedX else rectF.centerX(),
            if (localPressedX != 0f) y + localPressedY else rectF.centerY(),
            radius,
            rectFPaint
        )
    }

    private fun RuleTreeNode.determineRadii() {
        val r = targetHeight / 2f
        when {
            isRightRounded -> {
                cornerRadii[2] = r; cornerRadii[3] = r; cornerRadii[4] = r; cornerRadii[5] = r
                cornerRadii[0] = 0f; cornerRadii[1] = 0f; cornerRadii[6] = 0f; cornerRadii[7] = 0f
            }

            isLeftRounded -> {
                cornerRadii[0] = r; cornerRadii[1] = r; cornerRadii[6] = r; cornerRadii[7] = r
                cornerRadii[2] = 0f; cornerRadii[3] = 0f; cornerRadii[4] = 0f; cornerRadii[5] = 0f
            }
        }
    }

}