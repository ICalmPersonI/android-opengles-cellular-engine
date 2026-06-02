package com.calmperson.rule_registry.rule_view

import android.R
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.CornerPathEffect
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import android.util.AttributeSet
import android.util.TypedValue
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import androidx.annotation.AttrRes
import androidx.annotation.ColorInt
import androidx.core.graphics.ColorUtils
import com.calmperson.animation_transition_manager.AnimationTransitionExecutor
import com.calmperson.animation_transition_manager.buildTransition
import com.calmperson.rule.Rule
import kotlin.math.roundToInt
import com.calmperson.rule_registry.rule_view.tree.RuleTree
import com.calmperson.rule_registry.rule_view.tree.RuleTreeColorMask
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.RuleTreeUtils
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType
import com.calmperson.rule_registry.rule_view.tree.parser.ColorProvider
import com.calmperson.rule_registry.rule_view.tree.parser.NodeMeasurer
import com.calmperson.rule_registry.rule_view.tree.parser.RuleParser
import com.calmperson.rule_registry.rule_view.tree.parser.RuleTreeNodeDummy
import com.calmperson.rule_registry.rule_view.tree.parser.StringProvider
import java.util.UUID
import kotlin.collections.forEach

class RuleView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    companion object {
        private val TAG = RuleView::class.simpleName!!
    }

    private val transitionExecutor = AnimationTransitionExecutor<RuleTree, RuleTreeNode>(this)

    private var treeVerticalGap: Float = 24f
    private var nodePadding: Float = 12f
    private var nodeDefaultWidth: Float = 14f
    private var onClickListener: ((event: RuleViewClickEvent) -> Unit)? = null


    private val treeProjMat = Matrix()
    private val treePaint = Paint().apply {
        isAntiAlias = true
        pathEffect = CornerPathEffect(8f)
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }

    private val textPaint = TextPaint(TextPaint.ANTI_ALIAS_FLAG).apply {
        textSize = 14f
        typeface = Typeface.DEFAULT
    }

    private val treeColorMask = RuleTreeColorMask(
        rippleColor = Color.GRAY
    )
    private val treeRenderer = RuleViewRenderer(
        context = context,
        colorMask = treeColorMask,
        projMat = treeProjMat,
        treePaint = treePaint,
        textPaint = textPaint
    )

    private val nodeMeasurer = object : NodeMeasurer {

        override fun measureWidth(dummy: RuleTreeNodeDummy): Float {
            return when (dummy) {
                is RuleTreeNodeDummy.RuleTreeTextNodeDummy -> textPaint.measureText(dummy.text)
                is RuleTreeNodeDummy.RuleTreeIconNodeDummy -> nodeDefaultWidth
            }
        }

        override fun measureHeight(dummy: RuleTreeNodeDummy): Float {
            val fm = textPaint.getFontMetrics()
            return fm.descent - fm.ascent
        }
    }

    private val stringProvider = object : StringProvider {

        override fun getString(resId: Int): String {
            return resources.getString(resId)
        }

        override fun getString(resId: Int, vararg formatArgs: Any): String {
            val mappedArgs = formatArgs.map { arg ->
                when (arg) {
                    is UByte -> arg.toInt()
                    is UShort -> arg.toInt()
                    is UInt -> arg.toLong()
                    is ULong -> arg.toString()
                    else -> arg
                }
            }.toTypedArray()

            return resources.getString(resId, *mappedArgs)
        }

    }

    private val colorProvider = object : ColorProvider {

        private val primary = context.getColorFromAttr(com.google.android.material.R.attr.colorPrimarySurface)
        private val secondary = context.getColorFromAttr(com.google.android.material.R.attr.colorSecondary)
        private val tertiary = context.getColorFromAttr(com.google.android.material.R.attr.colorTertiary)

        private val onPrimary = context.getColorFromAttr(com.google.android.material.R.attr.colorOnPrimarySurface)
        private val onSecondary = context.getColorFromAttr(com.google.android.material.R.attr.colorOnSecondary)
        private val onTertiary = context.getColorFromAttr(com.google.android.material.R.attr.colorOnTertiary)

        override fun getBackgroundColor(type: RuleTreeNodeType, uuid: UUID): Int = when (type) {
            is RuleTreeNodeType.RootBody -> primary
            is RuleTreeNodeType.ButtonNode -> primary
            is RuleTreeNodeType.ConditionNodeBody -> tertiary
            is RuleTreeNodeType.ConditionNodePrefix -> tertiary
            is RuleTreeNodeType.ConditionNodeThenBranchRoot -> tertiary
            is RuleTreeNodeType.ConditionNodeElseBranchRoot -> tertiary
            else -> generateUuIdShadedPalette(secondary, uuid)
        }

        override fun getOnBackgroundColor(type: RuleTreeNodeType): Int = when (type) {
            is RuleTreeNodeType.RootBody -> onPrimary
            is RuleTreeNodeType.ButtonNode -> onPrimary
            is RuleTreeNodeType.ConditionNodeBody -> onTertiary
            is RuleTreeNodeType.ConditionNodePrefix -> onTertiary
            is RuleTreeNodeType.ConditionNodeThenBranchRoot -> onTertiary
            is RuleTreeNodeType.ConditionNodeElseBranchRoot -> onTertiary
            else -> onSecondary
        }

        private val hsl = FloatArray(3)
        private val contrastSteps = floatArrayOf(0f, 30f, 60f, 90f, 120f)
        private fun generateUuIdShadedPalette(baseColor: Int, uuid: UUID): Int {
            ColorUtils.colorToHSL(baseColor, hsl)

            val step = contrastSteps[
                (uuid.hashCode().toUInt().toInt() and Int.MAX_VALUE) % contrastSteps.size
            ]

            return ColorUtils.HSLToColor(
                floatArrayOf(
                    (hsl[0] + step) % 360f,
                    hsl[1],
                    hsl[2]
                )
            )
        }

        @ColorInt
        private fun Context.getColorFromAttr(@AttrRes attr: Int): Int {
            val typedValue = TypedValue()
            theme.resolveAttribute(attr, typedValue, true)
            return typedValue.data
        }

    }

    private val ruleParser = RuleParser(
        stringProvider = stringProvider,
        nodeMeasurer = nodeMeasurer,
        colorProvider = colorProvider
    )

    private var ruleTree: RuleTree = ruleParser.parse(null)

    fun update(rule: Rule?) {
        val old = ruleTree
        val new = ruleParser.parse(rule)

        val diff = RuleTreeUtils.computeDiff(
            old = old.groups.keys,
            new = new.groups.keys
        )

        new.applyStateFrom(old, diff.unchanged)

        val oldCopy = old.copy()
        val newCopy = new.copy()

        val transition = buildTransition {

            setSnapshot(oldCopy)
            val oldCopyRemoved = oldCopy.getNodesByDomainIds(diff.removed)
            val oldCopyUnchanged = oldCopy.getNodesByDomainIds(diff.unchanged)

            parallel {
                animate(
                    items = oldCopyRemoved,
                    range = { node -> node.scaleWidth to 0f },
                    onUpdate = { node, value -> node.alpha = value; node.scaleWidth = value },
                    onEnd = { node -> node.isVisible = false }
                )

            }


            setSnapshot(newCopy)
            val newCopyAdded = newCopy.getNodesByDomainIds(diff.added)
            val newCopyUnchanged = newCopy.getNodesByDomainIds(diff.unchanged)

            newCopyAdded.forEach { node ->
                node.scaleWidth = 0f; node.alpha = 0f; node.isVisible = false
            }

            parallel {
                animate(
                    items = newCopyAdded.filter { node -> node.type is RuleTreeNodeType.TextNode },
                    range = { node -> node.scaleWidth to 1f },
                    onStart = { node -> node.isVisible = true },
                    onUpdate = { node, value ->
                        node.alpha = value; node.scaleWidth = value
                    }
                )

                val oldLevels = newCopyUnchanged
                    .zip(oldCopyUnchanged)
                    .associate { (new, old) -> new.instanceId to old.level }
                animate(
                    items = newCopyUnchanged,
                    range = { node ->
                        val oldLevel = oldLevels.getValue(node.instanceId)
                        val startScale = node.calculateLevelScale(oldLevel)
                        startScale to 1f
                    },
                    onUpdate = { node, value -> node.scaleLevel = value }
                )
            }

        }
        transitionExecutor.execute(transition)

        // commit changes

        ruleTree = new

        invalidate()
    }

    fun setOnClickListener(listener: (event: RuleViewClickEvent) -> Unit) {
        this.onClickListener = listener
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()

        val typedValue = TypedValue()
        context.theme.resolveAttribute(R.attr.colorControlHighlight, typedValue, true)
        treeColorMask.rippleColor = typedValue.data
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()

        transitionExecutor.cancelAll()
    }

    private val treeBounds = RectF()

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        treeRenderer.computeTreeBounds(treeBounds)

        val widthMode = MeasureSpec.getMode(widthMeasureSpec)
        val widthSize = MeasureSpec.getSize(widthMeasureSpec)

        val desiredWidth = treeBounds.width().roundToInt()
        val finalWidth = when (widthMode) {
            MeasureSpec.EXACTLY -> widthSize
            MeasureSpec.AT_MOST -> minOf(desiredWidth, widthSize)
            MeasureSpec.UNSPECIFIED -> desiredWidth
            else -> desiredWidth
        }


        val heightMode = MeasureSpec.getMode(heightMeasureSpec)
        val heightSize = MeasureSpec.getSize(heightMeasureSpec)

        val desiredHeight = treeBounds.height().roundToInt()
        val finalHeight = when (heightMode) {
            MeasureSpec.EXACTLY -> heightSize
            MeasureSpec.AT_MOST -> minOf(desiredHeight, heightSize)
            MeasureSpec.UNSPECIFIED -> desiredHeight
            else -> desiredHeight
        }

        setMeasuredDimension(finalWidth, finalHeight)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)

        if (w > 0 && h > 0) {
            treeColorMask.resize(w, h)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        (transitionExecutor.snapshot ?: ruleTree).let { tree ->
            treeRenderer.draw(
                canvas = canvas,
                ruleTree = tree,
                verticalGap = treeVerticalGap,
                nodePadding = nodePadding
            )
        }
    }

    private val gestureListener = object : GestureDetector.SimpleOnGestureListener() {
        override fun onScroll(
            e1: MotionEvent?,
            e2: MotionEvent,
            distanceX: Float,
            distanceY: Float
        ): Boolean {
            treeProjMat.postTranslate(-distanceX, -distanceY)
            invalidate()
            return true
        }

        override fun onDown(e: MotionEvent): Boolean = true
    }

    private val gestureDetector = GestureDetector(context, gestureListener)

    private val scaleDetector = ScaleGestureDetector(
        context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                val scale = detector.scaleFactor
                treeProjMat.postScale(
                    scale,
                    scale,
                    detector.focusX,
                    detector.focusY
                )
                invalidate()
                return true
            }
        }
    )

    private var pressedNode: RuleTreeNode? = null

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)
        gestureDetector.onTouchEvent(event)

        val tree = ruleTree

        val world = treeProjMat.screenToWorld(event.x, event.y) ?: return false
        val curr = tree.findNodeAt(world.x, world.y)

        curr?.setPressPoint(world.x, world.y)

        when (event.action) {
            MotionEvent.ACTION_DOWN -> curr?.let { node ->
                showRipple(node)
                pressedNode = curr
            }

            MotionEvent.ACTION_UP -> pressedNode?.let { node ->
                if (node.type is RuleTreeNodeType.TextNode) {
                    showControlButtons(node)
                } else {
                    resetAllRipples()

                    when (node.type) {
                        is RuleTreeNodeType.AddLeftButton -> RuleViewClickEvent.AddLeft(node.domainId.value)
                        is RuleTreeNodeType.RootAddRightButton -> RuleViewClickEvent.RootAddRight(node.domainId.value)
                        is RuleTreeNodeType.ActionNodeAddRightButton -> RuleViewClickEvent.ActionNodeAddRight(node.domainId.value)
                        is RuleTreeNodeType.ConditionNodeThenBranchRootAddRightButton -> RuleViewClickEvent.ConditionNodeThenBranchAddRight(node.domainId.value)
                        is RuleTreeNodeType.ConditionNodeElseBranchRootAddRightButton -> RuleViewClickEvent.ConditionNodeElseBranchAddRight(node.domainId.value)
                        is RuleTreeNodeType.EditButton -> RuleViewClickEvent.Edit(node.domainId.value)
                        is RuleTreeNodeType.DeleteButton -> RuleViewClickEvent.Delete(node.domainId.value)
                        else -> null
                    }?.let { event -> onClickListener?.invoke(event) }
                }

                pressedNode = null
            }

            else -> pressedNode?.let { node ->
                if (RuleTreeUtils.isPointInPolygon(world.x, world.y, node.getPoints(tree.lookup))) return@let
                resetAllRipples()
                pressedNode = null
            }
        }

        return true
    }

    private fun Matrix.screenToWorld(x: Float, y: Float): PointF? {
        val pts = floatArrayOf(x, y)
        val inverse = Matrix()
        return if (invert(inverse)) {
            inverse.mapPoints(pts)
            val worldX = pts[0]
            val worldY = pts[1]
            PointF(worldX, worldY)
        } else null
    }

    private fun showRipple(node: RuleTreeNode) {
        val tree = ruleTree

        val transition = buildTransition {
            val treeCopy = tree.copy()

            setSnapshot(treeCopy)
            parallel {
                animate(
                    items = listOf(treeCopy.lookup.getValue(node.instanceId)),
                    range = { node -> node.rippleProgress to 1f },
                    onStart = { node -> node.isPressed = true },
                    onUpdate = { node, value -> node.rippleProgress = value }
                )
            }
        }
        transitionExecutor.execute(transition)

        // commit changes

        node.isPressed = true
        node.rippleProgress = 1f

        invalidate()
    }


    private fun resetAllRipples() {
        val ruleTree = ruleTree

        val transition = buildTransition {
            val treeCopy = ruleTree.copy()

            setSnapshot(treeCopy)
            parallel {
                animate(
                    items = treeCopy.lookup.values.filter { node -> node.isPressed },
                    range = { node -> node.rippleProgress to 0f },
                    onUpdate = { node, value -> node.rippleProgress = value },
                    onEnd = { node -> node.isPressed = false }
                )
            }
        }

        transitionExecutor.execute(transition)

        // commit changes

        ruleTree.lookup.values
            .filter { node -> node.isPressed }
            .forEach { node ->
                node.isPressed = false
                node.rippleProgress = 0f
            }

        invalidate()
    }


    private fun showControlButtons(node: RuleTreeNode) {
        val tree = ruleTree
        val domainId = node.domainId

        val transition = buildTransition {
            val treeCopy = tree.copy()

            setSnapshot(treeCopy)
            parallel {
                // clear all ripples
                animate(
                    items = treeCopy.lookup.values.filter { node -> node.isPressed },
                    range = { node -> node.rippleProgress to 0f },
                    onUpdate = { node, value -> node.rippleProgress = value },
                    onEnd = { node -> node.isPressed = false }
                )

                // collapse other Spaces and Buttons
                animate(
                    items = treeCopy.lookup.values.filter { node ->
                        (node.type is RuleTreeNodeType.Space || node.type is RuleTreeNodeType.ButtonNode) && node.domainId != domainId
                    },
                    range = { node -> node.scaleWidth to 0f },
                    onUpdate = { node, value -> node.alpha = value; node.scaleWidth = value },
                    onEnd = { node -> node.isVisible = false }
                )

                // expand Spaces and RuleTreeIconNodes for the current domainId
                animate(
                    items = treeCopy.groups.getValue(domainId)
                        .members(treeCopy)
                        .filter { node -> node.type is RuleTreeNodeType.Space || node.type is RuleTreeNodeType.ButtonNode },
                    range = { node -> node.scaleWidth to 1f },
                    onStart = { node -> node.isVisible = true },
                    onUpdate = { node, value -> node.alpha = value; node.scaleWidth = value }
                )
            }
        }
        transitionExecutor.execute(transition)

        // commit changes

        // clear all ripples
        tree.lookup.values
            .filter { node -> node.isPressed }
            .forEach { node ->
                node.isPressed = false
                node.rippleProgress = 0f
            }

        // collapse other Spaces and Buttons
        tree.lookup.values
            .filter { node -> node.type is RuleTreeNodeType.Space || node.type is RuleTreeNodeType.ButtonNode }
            .forEach { node ->
                node.alpha = 0f
                node.scaleWidth = 0f
                node.isVisible = false
            }

        // expand Spaces and RuleTreeIconNodes for the current domainId
        tree.groups.getValue(domainId).members(tree)
            .filter { node -> node.type is RuleTreeNodeType.Space || node.type is RuleTreeNodeType.ButtonNode }
            .forEach { node ->
                node.alpha = 1f
                node.scaleWidth = 1f
                node.isVisible = true
            }

        invalidate()
    }


}