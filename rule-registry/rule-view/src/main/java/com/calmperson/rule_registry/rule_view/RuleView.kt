package com.calmperson.rule_registry.rule_view

import android.content.Context
import android.graphics.Canvas
import android.graphics.CornerPathEffect
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Bundle
import android.os.Parcel
import android.os.Parcelable
import android.text.TextPaint
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.SoundEffectConstants
import android.view.View
import android.view.accessibility.AccessibilityEvent
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.ViewCompat
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat
import androidx.customview.widget.ExploreByTouchHelper
import com.calmperson.animation_transition_manager.AnimationTransitionExecutor
import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.rule_registry.rule_view.RuleViewClickEvent.*
import com.calmperson.rule_registry.rule_view.cache.DrawableResCache
import com.calmperson.rule_registry.rule_view.cache.StringResCache
import com.calmperson.rule_registry.rule_view.tree.RuleTree
import com.calmperson.rule_registry.rule_view.tree.RuleTreeColorMask
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.RuleTreeUtils
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode.Companion.NO_RES
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode.Companion.unpackDomainId
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.*
import com.calmperson.rule_registry.rule_view.tree.node.group.NodeGroup
import com.calmperson.rule_registry.rule_view.tree.parser.RuleParser.parse
import kotlin.collections.forEach
import kotlin.math.roundToInt


class RuleView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs) {

    companion object {
        private val TAG = RuleView::class.simpleName!!

        private const val DEFAULT_TREE_VERTICAL_GAP = 24f
        private const val DEFAULT_NODE_PADDING = 12f
        private const val DEFAULT_SPACE_NODE_WIDTH = 24f
        private const val DEFAULT_CORNER_RADIUS = 8f
        private const val DEFAULT_TEXT_SIZE = 14f
        private val DEFAULT_TYPEFACE = Typeface.DEFAULT
    }

    private val accessibilityHelper = RuleViewAccessibilityHelper()

    private val transitionExecutor = AnimationTransitionExecutor<RuleTree, RuleTreeNode>(this)
    private val animationTransitionManager = AnimationTransitionManager(transitionExecutor)


    private var treeVerticalGap: Float = DEFAULT_TREE_VERTICAL_GAP
    private var nodePadding: Float = DEFAULT_NODE_PADDING
    private var spaceNodeWidth: Float = DEFAULT_SPACE_NODE_WIDTH
    private var onClickListener: ((event: RuleViewClickEvent) -> Unit)? = null

    private val projMat = Matrix()
    private val treePaint = Paint().apply {
        isAntiAlias = true
        pathEffect = CornerPathEffect(DEFAULT_CORNER_RADIUS)
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }

    private val textPaint = TextPaint(TextPaint.ANTI_ALIAS_FLAG).apply {
        textSize = DEFAULT_TEXT_SIZE
        typeface = DEFAULT_TYPEFACE
    }

    private val colorManager = ColorManager(context)
    private val stringCache = StringResCache(context)
    private val drawableCache = DrawableResCache(context)
    private val nodeMeasurer = NodeMeasurer(textPaint, stringCache)

    private val treeColorMask = RuleTreeColorMask(
        colorManager = colorManager,
        treePaint = treePaint
    )
    private val treeRenderer = Renderer(
        colorMask = treeColorMask,
        colorManager = colorManager,
        stringCache = stringCache,
        drawableCache = drawableCache,
        projMat = projMat,
        treePaint = treePaint,
        textPaint = textPaint
    )

    private var ruleTree: RuleTree
    private var expandedNodeId: Long? = null
    private var displayedErrorNodeId: Long? = null

    init {
        setBackgroundColor(colorManager.backgroundColor)
        setLayerType(LAYER_TYPE_SOFTWARE, null)

        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
        ViewCompat.setAccessibilityDelegate(this, accessibilityHelper)

        isClickable = false
        isFocusable = false
        isSoundEffectsEnabled = true

        attrs?.let {
            val typedArray =
                context.obtainStyledAttributes(it, R.styleable.RuleView, defStyleAttr, 0)

            try {
                treeVerticalGap = typedArray.getDimension(
                    R.styleable.RuleView_ruleView_verticalGap,
                    DEFAULT_TREE_VERTICAL_GAP
                )
                nodePadding = typedArray.getDimension(
                    R.styleable.RuleView_ruleView_nodePadding,
                    DEFAULT_NODE_PADDING
                )
                spaceNodeWidth = typedArray.getDimension(
                    R.styleable.RuleView_ruleView_spaceNodeWidth,
                    DEFAULT_SPACE_NODE_WIDTH
                )

                val fontResId = typedArray.getResourceId(R.styleable.RuleView_ruleView_font, 0)
                if (fontResId != 0) textPaint.typeface = ResourcesCompat.getFont(context, fontResId)
                textPaint.textSize = typedArray.getDimension(
                    R.styleable.RuleView_ruleView_fontSize,
                    DEFAULT_TEXT_SIZE
                )

                treePaint.pathEffect = CornerPathEffect(
                    typedArray.getDimension(
                        R.styleable.RuleView_ruleView_cornerRadius,
                        DEFAULT_CORNER_RADIUS
                    )
                )
            } finally {
                typedArray.recycle()
            }
        }

        ruleTree = parse(null).apply {
            nodeMeasurer.measureNodes(
                ruleTree = this,
                buttonNodeWidth = textPaint.nodeHeight(),
                spaceNodeWidth = spaceNodeWidth,
                nodeHeight = textPaint.nodeHeight(),
                nodePadding = nodePadding
            )
        }
    }

    fun update(rule: Rule?) {
        val old = ruleTree
        val new = parse(rule).apply {
            nodeMeasurer.measureNodes(
                ruleTree = this,
                buttonNodeWidth = textPaint.nodeHeight(),
                spaceNodeWidth = spaceNodeWidth,
                nodeHeight = textPaint.nodeHeight(),
                nodePadding = nodePadding
            )
        }

        val oldCopy = old.copy()
        val newCopy = new.copy()

        expandedNodeId?.let { id ->
            new.groups[id]?.let(NodeGroup::expand)
            newCopy.groups[id]?.let(NodeGroup::expand)
        }

        displayedErrorNodeId?.let { id ->
            new.groups[id]?.takeIf { !it.body.isValid }?.showErrorMessage()

            // Set error messages' scaleWidth to 0 to enable a smooth appearance animation.
            newCopy.groups[id]?.takeIf { !it.body.isValid }?.apply {
                this.errorMessage?.isVisible = true
                this.errorMessage?.scaleWidth = 0f
            }
        }

        animationTransitionManager.beginDataChange(oldCopy, newCopy)

        ruleTree = new

        invalidate()
    }

    fun setOnClickListener(listener: (event: RuleViewClickEvent) -> Unit) {
        this.onClickListener = listener
    }

    override fun onSaveInstanceState(): Parcelable {
        val superState = super.onSaveInstanceState()

        val savedState = SavedState(superState)
        savedState.expandedNodeId = expandedNodeId
        savedState.displayedErrorNodeId = displayedErrorNodeId

        return savedState
    }

    override fun onRestoreInstanceState(state: Parcelable?) {
        if (state !is SavedState) {
            super.onRestoreInstanceState(state)
            return
        }
        super.onRestoreInstanceState(state.superState)

        this.expandedNodeId = state.expandedNodeId
        this.displayedErrorNodeId = state.displayedErrorNodeId

        val tree = ruleTree
        this.expandedNodeId?.let { id ->
            tree.groups[id]?.let(NodeGroup::expand)
        }
        this.displayedErrorNodeId?.let { id ->
            tree.groups[id]?.let(NodeGroup::showErrorMessage)
        }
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

        val tree = transitionExecutor.snapshot ?: ruleTree

        treeRenderer.draw(
            canvas = canvas,
            ruleTree = tree,
            verticalGap = treeVerticalGap
        )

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
                if (RuleTreeUtils.isPointInPolygon(world.x, world.y, node.points())) return true
                resetAllRipples()
                pressedNode = null

            }
        }

        return true
    }

    override fun performClick(): Boolean {
        val node = pressedNode ?: return false
        super.performClick()

        when (node.type) {
            is NodeGroupBody -> expandNodeGroup(node.id)
            is ShowErrorMessageButton -> showErrorMessage(node.id)
            else -> {
                if (node.type !is IconButton.External) return false

                val event = when (node.type) {
                    is RootAddRightIconButton -> RootAddRight(node.unpackDomainId())
                    is ActionAddRightIconButton -> ActionNodeAddRight(node.unpackDomainId())
                    is ConditionThenBranchRootAddRightIconButton -> ConditionNodeThenBranchAddRight(node.unpackDomainId())
                    is ConditionElseBranchRootAddRightIconButton -> ConditionNodeElseBranchAddRight(node.unpackDomainId())
                    is EditIconButton -> Replace(node.unpackDomainId())
                    is DeleteIconButton -> Delete(node.unpackDomainId())
                    is SwapBranchesIconButton -> SwapBranches(node.unpackDomainId())
                    is ActionAddLeftIconButton -> AddLeft(node.unpackDomainId())
                    is ConditionAddLeftIconButton -> AddLeft(node.unpackDomainId())
                }

                onClickListener?.invoke(event)
            }
        }

        playSoundEffect(SoundEffectConstants.CLICK)

        return true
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

        val old = tree.copy()

        ruleTree.nodes
            .filter(RuleTreeNode::isPressed)
            .forEach { node ->
                node.isPressed = false
                node.rippleProgress = 0f
            }

        node.isPressed = true
        node.rippleProgress = 1f

        val new = tree.copy()
        animationTransitionManager.beginStateChange(old, new, old.nodes.size)

        invalidate()
    }


    private fun resetAllRipples() {
        val tree = ruleTree

        val old = tree.copy()

        ruleTree.nodes
            .filter(RuleTreeNode::isPressed)
            .forEach { node ->
                node.isPressed = false
                node.rippleProgress = 0f
            }

        val new = tree.copy()
        animationTransitionManager.beginStateChange(old, new, old.nodes.size)

        invalidate()
    }

    private fun expandNodeGroup(domainId: Long) {
        val tree = ruleTree

        val old = tree.copy()

        collapseAllNodes()

        val group = tree.groups.getValue(domainId)
        if (domainId == expandedNodeId) {
            group.collapse()
            expandedNodeId = null
        } else {
            group.expand()
            expandedNodeId = domainId
        }

        val new = tree.copy()

        animationTransitionManager.beginStateChange(old, new, old.nodes.size)

        invalidate()
    }

    private fun collapseAllNodes() {
        val tree = ruleTree

        val iterator = tree.groups.long2ObjectEntrySet().iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            entry.value.collapse()
        }
    }

    private fun showErrorMessage(domainId: Long) {
        val tree = ruleTree
        val old = tree.copy()

        hideAllErrorMessages()

        val group = tree.groups.getValue(domainId)
        if (domainId == displayedErrorNodeId) {
            group.hideErrorMessage()
            displayedErrorNodeId = null
        } else {
            group.showErrorMessage()
            displayedErrorNodeId = domainId
        }

        val new = tree.copy()
        animationTransitionManager.beginStateChange(old, new, old.nodes.size)


        invalidate()
    }

    private fun hideAllErrorMessages() {
        val tree = ruleTree

        val iterator = tree.groups.long2ObjectEntrySet().iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            entry.value.hideErrorMessage()
        }
    }

    private fun TextPaint.nodeHeight(): Float = fontMetrics.descent - fontMetrics.ascent

    private val contentDescriptionCache = StringResCache(context)

    inner class RuleViewAccessibilityHelper : ExploreByTouchHelper(this) {

        private val localBounds = Rect()
        private val screenBounds = Rect()
        private val windowBounds = Rect()

        private val localPts = FloatArray(4)
        private val viewOffset = IntArray(2)


        override fun getVirtualViewAt(x: Float, y: Float): Int {
            val world = mapScreenToWorld(x, y) ?: return INVALID_ID
            val node = ruleTree.findNodeAt(world.x, world.y)
            return node?.index ?: INVALID_ID
        }

        override fun getVisibleVirtualViews(ids: MutableList<Int>) {
            val nodes = ruleTree.nodes
            var i = 0
            while (i < nodes.size) {
                val node = nodes[i++]
                if (!node.isVisible || !node.isClickable) continue
                if (node.bounds().width == 0f || node.bounds().height == 0f) continue
                ids.add(node.index)
            }
        }

        override fun onPopulateNodeForVirtualView(
            index: Int,
            nodeInfo: AccessibilityNodeInfoCompat
        ) {
            if (index == INVALID_ID) throw IllegalStateException("Unexpected INVALID_ID received.")

            val node = ruleTree.nodes[index]

            nodeInfo.isClickable = true
            nodeInfo.isFocusable = true
            nodeInfo.isScreenReaderFocusable = true
            nodeInfo.isVisibleToUser = true
            nodeInfo.addAction(AccessibilityNodeInfoCompat.ACTION_CLICK)

            val bounds = node.bounds()

            localPts[0] = bounds.left
            localPts[1] = bounds.top
            localPts[2] = bounds.right
            localPts[3] = bounds.bottom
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

            nodeInfo.contentDescription = if (node.contentDescriptionResId != NO_RES) {
                contentDescriptionCache.getString(
                    node.index,
                    node.contentDescriptionResId,
                    node.contentDescriptionArgs
                )
            } else ""

        }

        private val src = RectF()
        private val dst = RectF()

        override fun onPopulateEventForVirtualView(index: Int, event: AccessibilityEvent) {
            if (index == INVALID_ID) throw IllegalStateException("Unexpected INVALID_ID received.")

            super.onPopulateEventForVirtualView(index, event)

            val node = ruleTree.nodes[index]
            val bounds = node.bounds()

            if (event.eventType == AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED) {
                val paddingX = width.toFloat() * 0.25f
                val paddingY = height.toFloat() * 0.25f

                src.set(
                    bounds.left - paddingX,
                    bounds.top - paddingY,
                    bounds.right + paddingX,
                    bounds.bottom + paddingY
                )
                dst.set(0f, 0f, width.toFloat(), height.toFloat())
                projMat.setRectToRect(src, dst, Matrix.ScaleToFit.CENTER)

                invalidate()
            }

        }

        override fun onPerformActionForVirtualView(
            index: Int,
            action: Int,
            arguments: Bundle?
        ): Boolean {
            if (index == INVALID_ID) throw IllegalStateException("Unexpected INVALID_ID received.")

            val node = ruleTree.nodes[index]
            return when (action) {
                AccessibilityNodeInfoCompat.ACTION_CLICK -> {
                    pressedNode = node
                    performClick()
                    pressedNode = null

                    sendEventForVirtualView(index, AccessibilityEvent.TYPE_VIEW_CLICKED)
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


    class SavedState : BaseSavedState {

        var expandedNodeId: Long? = null
        var displayedErrorNodeId: Long? = null

        constructor(superState: Parcelable?) : super(superState)

        constructor(source: Parcel) : super(source) {
            expandedNodeId = source.read()
            displayedErrorNodeId = source.read()
        }

        override fun writeToParcel(out: Parcel, flags: Int) {
            super.writeToParcel(out, flags)
            expandedNodeId?.let(out::writeLong)?.run { out.writeLong(NO_ID) }
            displayedErrorNodeId?.let(out::writeLong)?.run { out.writeLong(NO_ID) }
        }

        private fun Parcel.read(): Long? {
            val value = readLong()
            return if (value == NO_ID) null else value
        }

        companion object {

            private const val NO_ID = -1L

            @JvmField
            val CREATOR: Parcelable.Creator<SavedState> = object : Parcelable.Creator<SavedState> {
                override fun createFromParcel(source: Parcel): SavedState {
                    return SavedState(source)
                }

                override fun newArray(size: Int): Array<SavedState?> {
                    return arrayOfNulls(size)
                }
            }
        }
    }

}