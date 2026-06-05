package com.calmperson.rule_registry.rule_view

import android.R
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.CornerPathEffect
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Bundle
import android.text.TextPaint
import android.util.AttributeSet
import android.util.TypedValue
import android.view.GestureDetector
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.SoundEffectConstants
import android.view.View
import android.view.accessibility.AccessibilityEvent
import androidx.annotation.AttrRes
import androidx.annotation.ColorInt
import androidx.core.graphics.ColorUtils
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.customview.widget.ExploreByTouchHelper
import com.calmperson.animation_transition_manager.AnimationTransitionExecutor
import com.calmperson.animation_transition_manager.buildTransition
import com.calmperson.rule.Rule
import kotlin.math.roundToInt
import com.calmperson.rule_registry.rule_view.tree.RuleTree
import com.calmperson.rule_registry.rule_view.tree.RuleTreeColorMask
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.RuleTreeUtils
import com.calmperson.rule_registry.rule_view.tree.node.InstanceId
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.*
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

    private val accessibilityHelper = RuleViewAccessibilityHelper()

    private val transitionExecutor = AnimationTransitionExecutor<RuleTree, RuleTreeNode>(this)

    private var treeVerticalGap: Float = 24f
    private var nodePadding: Float = 12f
    private var nodeDefaultWidth: Float = 14f
    private var onClickListener: ((event: RuleViewClickEvent) -> Unit)? = null

    private val projMat = Matrix()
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
        projMat = projMat,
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
            is RootBody -> primary
            is IconButtonNode -> primary
            is ConditionNodeBody -> tertiary
            is ConditionNodePrefix -> tertiary
            is ConditionNodeThenBranchRoot -> tertiary
            is ConditionNodeElseBranchRoot -> tertiary
            else -> generateUuIdShadedPalette(secondary, uuid)
        }

        override fun getOnBackgroundColor(type: RuleTreeNodeType): Int = when (type) {
            is RootBody -> onPrimary
            is IconButtonNode -> onPrimary
            is ConditionNodeBody -> onTertiary
            is ConditionNodePrefix -> onTertiary
            is ConditionNodeThenBranchRoot -> onTertiary
            is ConditionNodeElseBranchRoot -> onTertiary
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

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES

        isClickable = false
        isFocusable = false
        isSoundEffectsEnabled = true

        ViewCompat.setAccessibilityDelegate(this, accessibilityHelper)
    }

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
                    items = newCopyAdded.filter { node -> node.type is TextNode },
                    range = { node -> node.scaleWidth to 1f },
                    onStart = { node -> node.isVisible = true },
                    onUpdate = { node, value ->
                        node.alpha = value; node.scaleWidth = value
                    }
                )

                val oldLevels = newCopyUnchanged
                    .zip(oldCopyUnchanged)
                    .associate { (new, old) -> new.instanceId to old }
                animate(
                    items = newCopyUnchanged,
                    range = { node ->
                        val old = oldLevels.getValue(node.instanceId)
                        val startScale = node.levelRatioFrom(old)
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

        if (transitionExecutor.snapshot == null) {
            accessibilityHelper.invalidateRoot()
        }
    }

    private val gestureListener = object : GestureDetector.SimpleOnGestureListener() {
        override fun onScroll(
            e1: MotionEvent?,
            e2: MotionEvent,
            distanceX: Float,
            distanceY: Float
        ): Boolean {
            projMat.postTranslate(-distanceX, -distanceY)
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
                projMat.postScale(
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


    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)
        gestureDetector.onTouchEvent(event)

        val tree = ruleTree

        val world = mapScreenToWorld(event.x, event.y) ?: return false
        val curr = tree.findNodeAt(world.x, world.y)

        curr?.setPressPoint(world.x, world.y)

        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                if (curr == null) return true
                showRipple(curr)
                pressedNode = curr
            }

            MotionEvent.ACTION_UP -> {
                if (pressedNode == null) return true
                resetAllRipples()
                performClick()
                pressedNode = null

            }

            else -> {
                val node = pressedNode ?: return true
                if (RuleTreeUtils.isPointInPolygon(world.x, world.y, node.points)) return true
                resetAllRipples()
                pressedNode = null

            }
        }

        return true
    }

    override fun performClick(): Boolean {
        val node = pressedNode ?: return false

        super.performClick()

        if (node.type is TextNode) {
            showControlButtons(node)
        } else {
            val event = when (node.type) {
                is AddLeftIconButton -> RuleViewClickEvent.AddLeft(node.domainId.value)
                is RootAddRightIconButton -> RuleViewClickEvent.RootAddRight(node.domainId.value)
                is ActionNodeAddRightIconButton -> RuleViewClickEvent.ActionNodeAddRight(node.domainId.value)
                is ConditionNodeThenBranchRootAddRightIconButton -> RuleViewClickEvent.ConditionNodeThenBranchAddRight(node.domainId.value)
                is ConditionNodeElseBranchRootAddRightIconButton -> RuleViewClickEvent.ConditionNodeElseBranchAddRight(node.domainId.value)
                is EditIconButton -> RuleViewClickEvent.Edit(node.domainId.value)
                is DeleteIconButton -> RuleViewClickEvent.Delete(node.domainId.value)
                else -> return false
            }

            onClickListener?.invoke(event)
        }

        playSoundEffect(SoundEffectConstants.CLICK)

        return true
    }

    fun mapWorldToScreen(worldX: Float, worldY: Float): PointF {
        val pts = floatArrayOf(worldX, worldY)
        projMat.mapPoints(pts)
        return PointF(pts[0], pts[1])
    }

    private fun mapScreenToWorld(x: Float, y: Float): PointF? {
        val pts = floatArrayOf(x, y)
        val inverse = Matrix()
        return if (projMat.invert(inverse)) {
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
                        (node.type is Space || node.type is IconButtonNode) && node.domainId != domainId
                    },
                    range = { node -> node.scaleWidth to 0f },
                    onUpdate = { node, value -> node.alpha = value; node.scaleWidth = value },
                    onEnd = { node -> node.isVisible = false }
                )

                // expand Spaces and RuleTreeIconNodes for the current domainId
                animate(
                    items = treeCopy.groups.getValue(domainId)
                        .members(treeCopy)
                        .filter { node -> node.type is Space || node.type is IconButtonNode },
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
            .filter { node -> node.type is Space || node.type is IconButtonNode }
            .forEach { node ->
                node.alpha = 0f
                node.scaleWidth = 0f
                node.isVisible = false
            }

        // expand Spaces and RuleTreeIconNodes for the current domainId
        tree.groups.getValue(domainId).members(tree)
            .filter { node -> node.type is Space || node.type is IconButtonNode }
            .forEach { node ->
                node.alpha = 1f
                node.scaleWidth = 1f
                node.isVisible = true
            }

        invalidate()
    }

    inner class RuleViewAccessibilityHelper : ExploreByTouchHelper(this) {

        private val localBounds = Rect()
        private val screenBounds = Rect()
        private val windowBounds = Rect()

        private val localPts = FloatArray(4)
        private val viewOffset = IntArray(2)


        override fun getVirtualViewAt(x: Float, y: Float): Int {
            val world = mapScreenToWorld(x, y) ?: return INVALID_ID
            val node = ruleTree.findNodeAt(world.x, world.y)
            return node?.instanceId?.value ?: INVALID_ID
        }

        override fun getVisibleVirtualViews(ids: MutableList<Int>) {
            ruleTree.nodes.filterNotNull().filter { node ->
                node.isVisible && node.isClickable && node.bounds.width != 0f && node.bounds.height != 0f
            }.forEach { node ->
                ids.add(node.instanceId.value)
            }
        }

        override fun onPopulateNodeForVirtualView(
            virtualViewId: Int,
            nodeInfo: AccessibilityNodeInfoCompat
        ) {
            val instanceId = InstanceId(virtualViewId)
            val node = ruleTree.lookup[instanceId]

            if (node == null) {
                localBounds.set(0, 0, 1, 1)
                nodeInfo.setBoundsInParent(localBounds)
                nodeInfo.contentDescription = ""
                return
            }

            nodeInfo.className = View::class.java.simpleName
            nodeInfo.isClickable = true
            nodeInfo.isFocusable = true
            nodeInfo.isScreenReaderFocusable = true
            nodeInfo.isVisibleToUser = true
            nodeInfo.addAction(AccessibilityNodeInfoCompat.ACTION_CLICK)

            localPts[0] = node.bounds.left
            localPts[1] = node.bounds.top
            localPts[2] = node.bounds.right
            localPts[3] = node.bounds.bottom
            projMat.mapPoints(localPts)

            localBounds.set(
                localPts[0].toInt(),
                localPts[1].toInt(),
                localPts[2].toInt(),
                localPts[3].toInt()
            )

            getLocationOnScreen(viewOffset)
            val viewXOnScreen = viewOffset[0]
            val viewYOnScreen = viewOffset[1]
            screenBounds.set(
                localBounds.left + viewXOnScreen,
                localBounds.top + viewYOnScreen,
                localBounds.right + viewXOnScreen,
                localBounds.bottom + viewYOnScreen
            )

            getLocationInWindow(viewOffset)
            val viewXInWindow = viewOffset[0]
            val viewYInWindow = viewOffset[1]
            windowBounds.set(
                localBounds.left + viewXInWindow,
                localBounds.top + viewYInWindow,
                localBounds.right + viewXInWindow,
                localBounds.bottom + viewYInWindow
            )

            nodeInfo.setBoundsInParent(localBounds)
            nodeInfo.setBoundsInScreen(screenBounds)
            nodeInfo.setBoundsInWindow(windowBounds)

            nodeInfo.contentDescription = node.text ?: ""
        }

        private val src = RectF()
        private val dst = RectF()

        override fun onPopulateEventForVirtualView(virtualViewId: Int, event: AccessibilityEvent) {
            super.onPopulateEventForVirtualView(virtualViewId, event)

            val instanceId = InstanceId(virtualViewId)
            val node = ruleTree.lookup[instanceId] ?: return

            if (event.eventType == AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED) {
                val paddingX = node.bounds.width * 0.2f
                val paddingY = node.bounds.height * 0.2f

                src.set(
                    node.bounds.left - paddingX,
                    node.bounds.top - paddingY,
                    node.bounds.right + paddingX,
                    node.bounds.bottom + paddingY
                )
                dst.set(0f, 0f, width.toFloat(), height.toFloat())
                projMat.setRectToRect(src, dst, Matrix.ScaleToFit.CENTER)

                invalidate()
            }

        }

        override fun onPerformActionForVirtualView(
            virtualViewId: Int,
            action: Int,
            arguments: Bundle?
        ): Boolean {
            val instanceId = InstanceId(virtualViewId)
            val node = ruleTree.lookup[instanceId]
            return when (action) {
                AccessibilityNodeInfoCompat.ACTION_CLICK -> {
                    pressedNode = node
                    performClick()
                    pressedNode = null

                    sendEventForVirtualView(virtualViewId, AccessibilityEvent.TYPE_VIEW_CLICKED)
                    true
                }
                else -> false
            }
        }
    }

    override fun dispatchHoverEvent(event: MotionEvent): Boolean {
        return accessibilityHelper.dispatchHoverEvent(event) || super.dispatchHoverEvent(event)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        return accessibilityHelper.dispatchKeyEvent(event) || super.dispatchKeyEvent(event)
    }

    override fun onFocusChanged(gainFocus: Boolean, direction: Int, previouslyFocusedRect: Rect?) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect)
        accessibilityHelper.onFocusChanged(gainFocus, direction, previouslyFocusedRect)
    }

}