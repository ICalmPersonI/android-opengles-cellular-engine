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
import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.rule_registry.rule_view.RuleViewClickEvent.*
import com.calmperson.rule_registry.rule_view.RuleViewClickEvent.Delete
import com.calmperson.rule_registry.rule_view.RuleViewClickEvent.SwapBranches
import com.calmperson.rule_registry.rule_view.animation_transition.AnimationTransitionManager
import com.calmperson.rule_registry.rule_view.cache.DrawableResCache
import com.calmperson.rule_registry.rule_view.cache.StringResCache
import com.calmperson.rule_registry.rule_view.tree.RuleTree
import com.calmperson.rule_registry.rule_view.tree.RuleTreeColorMask
import com.calmperson.rule_registry.rule_view.tree.RuleTreeUtils
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode.Companion.NO_RES
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNode.Companion.unpackExternalId
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.*
import com.calmperson.rule_registry.rule_view.tree.node.group.NodeGroup
import com.calmperson.rule_registry.rule_view.tree.parser.RuleParser.parse
import kotlin.math.roundToInt


class RuleView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs) {

    companion object {
        private val TAG = RuleView::class.simpleName!!

        private const val PROJ_MAT_INITIAL_MARGIN_X = 10f
        private const val PROJ_MAT_INITIAL_MARGIN_Y = 10f

        private const val DEFAULT_TREE_VERTICAL_GAP = 24f
        private const val DEFAULT_NODE_PADDING = 12f
        private const val DEFAULT_SPACE_NODE_WIDTH = 24f
        private const val DEFAULT_NODE_CORNER_RADIUS = 8f
        private const val DEFAULT_TEXT_SIZE = 14f
        private val DEFAULT_TYPEFACE = Typeface.DEFAULT
    }

    private val accessibilityHelper = RuleViewAccessibilityHelper()

    private val animationTransitionManager = AnimationTransitionManager(this)


    private var treeVerticalGap: Float = DEFAULT_TREE_VERTICAL_GAP
    private var nodePadding: Float = DEFAULT_NODE_PADDING
    private var spaceNodeWidth: Float = DEFAULT_SPACE_NODE_WIDTH
    private var nodeCornerRadius: Float = DEFAULT_NODE_CORNER_RADIUS
    private var onClickListener: ((event: RuleViewClickEvent) -> Unit)? = null

    private val projMat = Matrix().apply {
        setTranslate(PROJ_MAT_INITIAL_MARGIN_X, PROJ_MAT_INITIAL_MARGIN_Y)
    }
    private val treePaint = Paint().apply {
        isAntiAlias = true
        pathEffect = CornerPathEffect(DEFAULT_NODE_CORNER_RADIUS)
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
    private var expandedNodeInternalId: Long? = null
    private var displayedErrorNodeInternalId: Long? = null

    init {
        setBackgroundColor(colorManager.backgroundColor)
        setLayerType(LAYER_TYPE_SOFTWARE, null)

        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
        ViewCompat.setAccessibilityDelegate(this, accessibilityHelper)

        isClickable = false
        isFocusable = false
        isSoundEffectsEnabled = true

        attrs?.let { set ->
            val typedArray = context.obtainStyledAttributes(
                set, R.styleable.RuleView, defStyleAttr, 0
            )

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

                nodeCornerRadius = typedArray.getDimension(
                    R.styleable.RuleView_ruleView_cornerRadius,
                    DEFAULT_NODE_CORNER_RADIUS
                )
                treePaint.pathEffect = CornerPathEffect(nodeCornerRadius)
            } finally {
                typedArray.recycle()
            }
        }

        ruleTree = parse(null).apply {
            nodeMeasurer.measureNodes(
                ruleTree = this,
                iconWidth = textPaint.nodeHeight(),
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
                iconWidth = textPaint.nodeHeight(),
                spaceNodeWidth = spaceNodeWidth,
                nodeHeight = textPaint.nodeHeight(),
                nodePadding = nodePadding
            )
        }

        val oldCopy = old.copy()
        val newCopy = new.copy()

        this@RuleView.expandedNodeInternalId?.let { id ->
            new.groups[id]?.let(NodeGroup::expand)
            newCopy.groups[id]?.let(NodeGroup::expand)
        }

        this@RuleView.displayedErrorNodeInternalId?.let { id ->
            new.groups[id]?.takeIf { !it.body.isValid }?.showErrorMessage()
            newCopy.groups[id]?.takeIf { !it.body.isValid }?.showErrorMessage()
        }

        animationTransitionManager.animateDataChangeTransition(oldCopy, newCopy)

        ruleTree = new

        invalidate()
    }

    fun focusOn(externalId: Int) {
        val tree = ruleTree
        val group = tree.getNodeGroupByExternalId(externalId)

        val viewWidth = width.toFloat()
        val viewHeight = height.toFloat()
        val bounds = group.body.bounds()

        val paddingX = viewWidth * 0.05f
        val paddingY = viewHeight * 0.05f

        val availableWidth = viewWidth - paddingX * 2
        val availableHeight = viewHeight - paddingY * 2

        val scaleX = if (bounds.width > availableWidth) availableWidth / bounds.width else 1f
        val scaleY = if (bounds.height > availableHeight) availableHeight / bounds.height else 1f
        val scale = minOf(scaleX, scaleY)

        val scaledWidth = bounds.width * scale

        val dx = (viewWidth - scaledWidth) / 2f - (bounds.left * scale)
        val dy = paddingY - (bounds.top * scale)

        projMat.setScale(scale, scale)
        projMat.postTranslate(dx, dy)

        invalidate()
    }

    class NodeScreenBounds(
        val points: FloatArray,
        val cornerRadius: Float
    )

    fun getNodeScreenBounds(externalId: Int): NodeScreenBounds {
        val tree = ruleTree
        val group = tree.getNodeGroupByExternalId(externalId)

        val location = IntArray(2)
        getLocationOnScreen(location)
        val windowOffsetX = location[0].toFloat()
        val windowOffsetY = location[1].toFloat()

        val globalMatrix = Matrix(projMat)
        globalMatrix.postTranslate(windowOffsetX, windowOffsetY)

        val points = group.body.points().copyOf()
        globalMatrix.mapPoints(points)

        return NodeScreenBounds(
            points = points,
            cornerRadius = nodeCornerRadius
        )
    }

    fun setOnClickListener(listener: (event: RuleViewClickEvent) -> Unit) {
        this.onClickListener = listener
    }

    override fun onSaveInstanceState(): Parcelable {
        val superState = super.onSaveInstanceState()

        val savedState = SavedState(superState)
        savedState.expandedNodeInternalId = this@RuleView.expandedNodeInternalId
        savedState.displayedErrorNodeInternalId = this@RuleView.displayedErrorNodeInternalId

        projMat.getValues(savedState.projMatValues)

        return savedState
    }

    override fun onRestoreInstanceState(state: Parcelable?) {
        if (state !is SavedState) {
            super.onRestoreInstanceState(state)
            return
        }
        super.onRestoreInstanceState(state.superState)

        this.expandedNodeInternalId = state.expandedNodeInternalId
        this.displayedErrorNodeInternalId = state.displayedErrorNodeInternalId

        val tree = ruleTree
        this.expandedNodeInternalId?.let { id ->
            tree.groups[id]?.let(NodeGroup::expand)
        }
        this.displayedErrorNodeInternalId?.let { id ->
            tree.groups[id]?.let(NodeGroup::showErrorMessage)
        }

        projMat.setValues(state.projMatValues)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()

        animationTransitionManager.cancelAll()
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

        val tree = animationTransitionManager.snapshot ?: ruleTree

        treeRenderer.draw(
            canvas = canvas,
            ruleTree = tree,
            verticalGap = treeVerticalGap
        )

        if (animationTransitionManager.snapshot == null) {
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
                animationTransitionManager.withAnimatedStateChange(tree) { showRipple(curr) }
                pressedNode = curr
            }

            MotionEvent.ACTION_UP -> {
                if (pressedNode == null) return true
                performClick()
                pressedNode = null

            }

            else -> {
                val node = pressedNode ?: return true
                if (RuleTreeUtils.isPointInPolygon(world.x, world.y, node.points())) return true
                animationTransitionManager.withAnimatedStateChange(tree) { resetAllRipples() }
                pressedNode = null

            }
        }

        return true
    }

    override fun performClick(): Boolean {
        val tree = ruleTree
        val node = pressedNode ?: return false
        super.performClick()

        when (node.type) {
            is NodeGroupBody -> animationTransitionManager.withAnimatedStateChange(tree) {
                resetAllRipples()
                collapseAllNodes()
                expandNodeGroup(node.id)
            }
            is ShowErrorMessageButton -> animationTransitionManager.withAnimatedStateChange(tree) {
                resetAllRipples()
                hideAllErrorMessages()
                showErrorMessage(node.id)
            }
            else -> {
                animationTransitionManager.withAnimatedStateChange(tree) { resetAllRipples() }
                if (node.type !is Button.External) return false

                val event = when (node.type) {
                    is RootAddRightNodeButton -> RootAddNodeRight(node.unpackExternalId(), node.type.nodeType)

                    is SetAddRightNodeButton -> AddNodeRight(node.unpackExternalId(), node.type.nodeType)

                    is ActionAddLeftNodeButton -> AddNodeLeft(node.unpackExternalId(), node.type.nodeType)
                    is ActionAddRightNodeButton -> AddNodeRight(node.unpackExternalId(), node.type.nodeType)

                    is ConditionAddLeftNodeButton -> AddNodeLeft(node.unpackExternalId(), node.type.nodeType)

                    is ConditionThenBranchRootAddRightNodeButton -> ConditionNodeThenBranchAddNodeRight(node.unpackExternalId(), node.type.nodeType)
                    is ConditionElseBranchRootAddRightNodeButton -> ConditionNodeElseBranchAddNodeRight(node.unpackExternalId(), node.type.nodeType)

                    EditButton -> Edit(node.unpackExternalId())
                    DeleteButton -> Delete(node.unpackExternalId())
                    SwapBranchesButton -> SwapBranches(node.unpackExternalId())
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
        ruleTree.nodes
            .filter(RuleTreeNode::isPressed)
            .forEach { node ->
                node.isPressed = false
                node.rippleProgress = 0f
            }

        node.isPressed = true
        node.rippleProgress = 1f
    }

    private fun resetAllRipples() {
        ruleTree.nodes
            .filter(RuleTreeNode::isPressed)
            .forEach { node ->
                node.isPressed = false
                node.rippleProgress = 0f
            }
    }

    private fun expandNodeGroup(internalId: Long) {
        val tree = ruleTree

        val group = tree.groups.getValue(internalId)
        if (internalId == this@RuleView.expandedNodeInternalId) {
            group.collapse()
            this@RuleView.expandedNodeInternalId = null
        } else {
            group.expand()
            this@RuleView.expandedNodeInternalId = internalId
        }
    }

    private fun collapseAllNodes() {
        val tree = ruleTree

        val iterator = tree.groups.long2ObjectEntrySet().iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            entry.value.collapse()
        }
    }

    private fun showErrorMessage(internalId: Long) {
        val tree = ruleTree

        val group = tree.groups.getValue(internalId)
        if (internalId == this@RuleView.displayedErrorNodeInternalId) {
            group.hideErrorMessage()
            this@RuleView.displayedErrorNodeInternalId = null
        } else {
            group.showErrorMessage()
            this@RuleView.displayedErrorNodeInternalId = internalId
        }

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
                if (!node.isClickable || node.targetHeight == 0f || node.targetWidth == 0f) continue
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

        /**
         * Handles camera movement when a virtual node is selected during accessibility navigation.
         */
        override fun onPopulateEventForVirtualView(index: Int, event: AccessibilityEvent) {
            if (index == INVALID_ID) throw IllegalStateException("Unexpected INVALID_ID received.")

            super.onPopulateEventForVirtualView(index, event)

            // Only update the viewport when the node gains accessibility focus
            if (event.eventType == AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED) {
                val node = ruleTree.nodes[index]

                val externalId = node.unpackExternalId()
                focusOn(externalId)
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

        var expandedNodeInternalId: Long? = null
        var displayedErrorNodeInternalId: Long? = null

        val projMatValues: FloatArray = FloatArray(9)

        constructor(superState: Parcelable?) : super(superState)

        constructor(source: Parcel) : super(source) {
            expandedNodeInternalId = source.readId()
            displayedErrorNodeInternalId = source.readId()

            source.readFloatArray(projMatValues)
        }

        override fun writeToParcel(out: Parcel, flags: Int) {
            super.writeToParcel(out, flags)

            expandedNodeInternalId?.let(out::writeLong)?.run { out.writeLong(NO_ID) }
            displayedErrorNodeInternalId?.let(out::writeLong)?.run { out.writeLong(NO_ID) }

            out.writeFloatArray(projMatValues)
        }

        private fun Parcel.readId(): Long? {
            val value = readLong()
            return if (value == NO_ID) null else value
        }

        companion object {

            private const val NO_ID = Long.MIN_VALUE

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