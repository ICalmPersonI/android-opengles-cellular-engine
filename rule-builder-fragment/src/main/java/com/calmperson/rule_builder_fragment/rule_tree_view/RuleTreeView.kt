package com.calmperson.rule_builder_fragment.rule_tree_view

import android.R
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.CornerPathEffect
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import android.util.AttributeSet
import android.util.TypedValue
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import com.calmperson.animation_transition_manager.AnimationTransitionExecutor
import com.calmperson.animation_transition_manager.buildTransition
import com.calmperson.rule.Rule
import kotlin.math.roundToInt
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.RuleTreeUtils.screenToWorld
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.AddLeftButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.AddRightButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DeleteButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.EditButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.RuleTree
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.RuleTreeColorMask
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.RuleTreeLayoutManager
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.RuleTreeMetrics
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.RuleTreeRenderer
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.RuleTreeUtils
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeIconNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeTextNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.Space

import java.util.UUID
import kotlin.collections.forEach

class RuleTreeView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    companion object {
        private val TAG = RuleTreeView::class.simpleName!!
    }

    private var onAddNodeLeftClickListener: ((nodeId: UUID) -> Unit)? = null
    private var onAddNodeRightClickListener: ((nodeId: UUID) -> Unit)? = null
    private var onEditNodeClickListener: ((nodeId: UUID) -> Unit)? = null
    private var onDeleteNodeClickListener: ((nodeId: UUID) -> Unit)? = null

    private val transitionExecutor = AnimationTransitionExecutor<RuleTree, RuleTreeNode>(this)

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

    private val treeMetrics = RuleTreeMetrics(
        nodeMetrics = RuleTreeMetrics.NodeMetrics(
            paddingStart = 12f,
            paddingTop = 12f,
            paddingEnd = 12f,
            paddingBottom = 12f,
            defaultHeight = run {
                val fm = textPaint.getFontMetrics()
                fm.descent - fm.ascent
            },
            defaultWidth = 14f
        ),
        verticalGap = 24f
    )

    private val treeBounds = RectF()

    private val treeProjMat = Matrix()

    private val treeColorMask = RuleTreeColorMask(rippleColor = Color.GRAY)

    private val treeLayoutManager = RuleTreeLayoutManager(
        object : RuleTreeLayoutManager.TextMeasurer {
            override fun measureWidth(text: String): Float = textPaint.measureText(text)
        }
    )
    private val treeRenderer = RuleTreeRenderer(
        context = context,
        colorMask = treeColorMask,
        projMat = treeProjMat,
        treeLayoutManager = treeLayoutManager,
        treeMetrics = treeMetrics,
        treePaint = treePaint,
        textPaint = textPaint
    )

    private var tree: RuleTree? = null

    fun update(rule: Rule?) {
        if (rule == null) {
            tree = null
            invalidate()
            return
        }

        val old = tree
        val new = rule?.let { RuleTree(it, context) }
        val transition = buildTransition {
            val oldCopy = old?.copy()
            val newCopy = new?.copy()

            val diff = RuleTreeUtils.computeDiff(
                old = oldCopy?.nodes?.filterNotNull()?.map { it.domainId },
                new = newCopy?.nodes?.filterNotNull()?.map { it.domainId }
            )

            if (diff.removed.isNotEmpty()) {
                setSnapshot(oldCopy)
                parallel {
                    oldCopy?.let { copy ->
                        animate(
                            items = copy.nodes.filterNotNull().filter { node -> (node is Space || node is RuleTreeIconNode)},
                            range = { node -> Pair(node.scaleX, 0f) },
                            onUpdate = { node, value ->
                                node.alpha = value
                                node.scaleX = value
                            },
                            onEnd = { node -> node.isVisible = false }
                        )
                    }
                    animate(
                        items = diff.removed.asSequence()
                            .map { domainId -> oldCopy?.groups[domainId] }
                            .filterNotNull()
                            .flatMap { list -> list }
                            .filter { node -> node is RuleTreeTextNode }
                            .toList(),
                        range = { node -> Pair(node.scaleX, 0f) },
                        onUpdate = { node, value ->
                            node.alpha = value
                            node.scaleX = value
                        },
                        onEnd = { node -> node.isVisible = false }
                    )
                }
            }

            if (diff.added.isNotEmpty()) {

                for (id in diff.added) {
                    newCopy?.groups[id]
                        ?.forEach { node ->
                        node.scaleX = 0f
                        node.alpha = 0f
                        node.isVisible = false
                    }
                }

                setSnapshot(newCopy)
                parallel {
                    animate(
                        items = diff.added.asSequence()
                            .map { domainId -> newCopy?.groups[domainId] }
                            .filterNotNull()
                            .flatMap { list -> list }
                            .filter { node -> node is RuleTreeTextNode }
                            .toList(),
                        range = { node -> Pair(node.scaleX, 1f) },
                        onStart = { node -> node.isVisible = true },
                        onUpdate = { node, value ->
                            node.alpha = value
                            node.scaleX = value
                        }
                    )
                }
            }

        }
        transitionExecutor.execute(transition)

        tree = new

        invalidate()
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

        (transitionExecutor.snapshot ?: tree)?.let {
            treeRenderer.draw(canvas, it)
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

        val tree = tree ?: return false

        val world = treeProjMat.screenToWorld(event.x, event.y) ?: return false
        val curr = tree.findNodeAt(world.x, world.y)

        curr?.let {
            it.localPressedX = world.x - curr.x
            it.localPressedY = world.y - curr.y
        }

        when (event.action) {
            MotionEvent.ACTION_DOWN -> curr?.let { node ->
                showRipple(node)
                pressedNode = curr
            }

            MotionEvent.ACTION_UP -> pressedNode?.let { node ->
                if (node is RuleTreeTextNode) {
                    showControlButtons(node)
                } else {
                    resetAllRipples()
                    when (node) {
                        is AddLeftButton -> onAddNodeLeftClickListener?.invoke(node.domainId.value)
                        is AddRightButton -> onAddNodeRightClickListener?.invoke(node.domainId.value)
                        is EditButton -> onEditNodeClickListener?.invoke(node.domainId.value)
                        is DeleteButton -> onDeleteNodeClickListener?.invoke(node.domainId.value)
                        else -> { }
                    }
                }
            }

            else -> pressedNode?.let { node ->
                if (RuleTreeUtils.isPointInPolygon(world.x, world.y, node.getBounds(tree.lookup))) return@let
                resetAllRipples()
                pressedNode = null
            }
        }

        return true
    }

    fun setOnAddNodeLeftClickListener(listener: (nodeId: UUID) -> Unit) {
        this.onAddNodeLeftClickListener = listener
    }

    fun setOnAddNodeRightClickListener(listener: (nodeId: UUID) -> Unit) {
        this.onAddNodeRightClickListener = listener
    }

    fun setOnEditNodeClickListener(listener: (nodeId: UUID) -> Unit) {
        this.onEditNodeClickListener = listener
    }

    fun setOnDeleteNodeClickListener(listener: (nodeId: UUID) -> Unit) {
        this.onDeleteNodeClickListener = listener
    }

    private fun showRipple(node: RuleTreeNode) {
        val tree = tree ?: return
        val transition = buildTransition {
            val treeCopy = tree.copy()

            setSnapshot(treeCopy)
            parallel {
                animate(
                    items = treeCopy.lookup[node.instanceId]?.let { listOf(it) } ?: emptyList(),
                    range = { node -> Pair(node.rippleProgress, 1f) },
                    onStart = { node -> node.isPressed = true },
                    onUpdate = { node, value -> node.rippleProgress = value }
                )
            }
        }
        transitionExecutor.execute(transition)

        node.isPressed = true; node.rippleProgress = 1f
        invalidate()
    }


    private fun resetAllRipples() {
        val tree = tree ?: return
        val transition = buildTransition {
            val treeCopy = tree.copy()

            setSnapshot(treeCopy)
            parallel {
                animate(
                    items = treeCopy.nodes.filterNotNull().filter { node -> node.isPressed },
                    range = { node -> Pair(node.rippleProgress, 0f) },
                    onUpdate = { node, value -> node.rippleProgress = value },
                    onEnd = { node -> node.isPressed = false }
                )
            }
        }

        transitionExecutor.execute(transition)

        tree.nodes.filterNotNull().filter { node -> node.isPressed }.forEach { node ->
            node.isPressed = false
            node.rippleProgress = 0f
        }

        invalidate()
    }

    private fun showControlButtons(node: RuleTreeNode) {
        val tree = tree ?: return
        val domainId = node.domainId

        val transition = buildTransition {
            val treeCopy = tree.copy()

            setSnapshot(treeCopy)
            parallel {
                // clear all ripples
                animate(
                    items = treeCopy.nodes.filterNotNull().filter { node -> node.isPressed },
                    range = { node -> Pair(node.rippleProgress, 0f) },
                    onUpdate = { node, value -> node.rippleProgress = value },
                    onEnd = { node -> node.isPressed = false }
                )

                // collapse other Spaces and RuleTreeIconNodes
                animate(
                    items = treeCopy.nodes.filterNotNull().filter { node -> (node is Space || node is RuleTreeIconNode) && node.domainId != domainId },
                    range = { node -> Pair(node.scaleX, 0f) },
                    onUpdate = { node, value ->
                        node.alpha = value
                        node.scaleX = value
                    },
                    onEnd = { node -> node.isVisible = false }
                )

                // expand Spaces and RuleTreeIconNodes for the current domainId
                animate(
                    items = treeCopy.groups[domainId]?.filter { node -> node is Space || node is RuleTreeIconNode } ?: emptyList(),
                    range = { node -> Pair(node.scaleX, 1f) },
                    onStart = { node -> node.isVisible = true },
                    onUpdate = { node, value ->
                        node.alpha = value
                        node.scaleX = value
                    }
                )
            }
        }
        transitionExecutor.execute(transition)

        // commit changes

        // clear all ripples
        tree.nodes.filterNotNull().filter { node -> node.isPressed }.forEach { node ->
            node.isPressed = false
            node.rippleProgress = 0f
        }

        // collapse other Spaces and RuleTreeIconNodes
        tree.nodes.filterNotNull()
            .filter { node -> (node is Space || node is RuleTreeIconNode) && node.isVisible }.forEach { node ->
            node.alpha = 0f
            node.scaleX = 0f
            node.isVisible = false
        }

        // expand Spaces and RuleTreeIconNodes for the current domainId
        tree.groups[domainId]
            ?.filter { node -> node is Space || node is RuleTreeIconNode }
            ?.forEach { node ->
                node.alpha = 1f
                node.scaleX = 1f
                node.isVisible = true
            }

        invalidate()
    }

}