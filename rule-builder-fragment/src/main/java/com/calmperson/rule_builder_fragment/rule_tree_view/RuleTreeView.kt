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
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.DeleteButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.EditButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.RuleTree
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.RuleTreeColorMask
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.RuleTreeMetrics
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.RuleTreeRenderer
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.RuleTreeUtils
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.ActionNodeAddRightButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.ElseBranchAddRightButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RootAddRightButton
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeIconNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.RuleTreeTextNode
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.Space
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.node.ThenBranchAddRightButton

import kotlin.collections.forEach

class RuleTreeView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    companion object {
        private val TAG = RuleTreeView::class.simpleName!!
    }

    private var onClickListener: ((event: RuleTreeViewClickEvent) -> Unit)? = null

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
            padding = 12f,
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

    private val treeRenderer = RuleTreeRenderer(
        context = context,
        colorMask = treeColorMask,
        projMat = treeProjMat,
        verticalGap = treeMetrics.verticalGap,
        treePaint = treePaint,
        textPaint = textPaint
    )

    private val nodeMeasurer = object : RuleTree.NodeMeasurer {

        override fun measureWidth(text: String?): Float {
            val nodeMetrics = treeMetrics.nodeMetrics
            return text?.let {
                textPaint.measureText(it)
            } ?: run {
                nodeMetrics.defaultWidth
            }
        }

        override fun measureHeight(text: String?): Float {
            val nodeMetrics = treeMetrics.nodeMetrics
            return nodeMetrics.defaultHeight
        }

    }

    private val stringResProvider = object : RuleTree.StringResProvider {

        override fun getString(resId: Int): String {
            return resources.getString(resId)
        }

        override fun getString(resId: Int, vararg formatArgs: Any): String {
            return resources.getString(resId, *formatArgs)
        }

    }

    private var ruleTree: RuleTree = RuleTree(
        rule = null,
        stringResProvider = stringResProvider,
        nodeMeasurer = nodeMeasurer,
        nodePadding = treeMetrics.nodeMetrics.padding
    )

    fun update(rule: Rule?) {
        val old = ruleTree
        val new = RuleTree(
            rule = rule,
            stringResProvider = stringResProvider,
            nodeMeasurer = nodeMeasurer,
            nodePadding = treeMetrics.nodeMetrics.padding
        )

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
                    items = newCopyAdded.filter { node -> node is RuleTreeTextNode  },
                    range = { node -> node.scaleWidth to 1f },
                    onStart = { node -> node.isVisible = true },
                    onUpdate = { node, value -> node.alpha = value;node.scaleWidth = value }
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

        (transitionExecutor.snapshot ?: ruleTree).let {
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
                if (node is RuleTreeTextNode) {
                    showControlButtons(node)
                } else {
                    resetAllRipples()

                    when (node) {
                        is AddLeftButton -> RuleTreeViewClickEvent.AddLeft(node.domainId)
                        is RootAddRightButton -> RuleTreeViewClickEvent.RootAddRight(node.domainId)
                        is ActionNodeAddRightButton -> RuleTreeViewClickEvent.ActionNodeAddRight(node.domainId)
                        is ThenBranchAddRightButton -> RuleTreeViewClickEvent.ConditionNodeThenBranchAddRight(node.domainId)
                        is ElseBranchAddRightButton -> RuleTreeViewClickEvent.ConditionNodeElseBranchAddRight(node.domainId)
                        is EditButton -> RuleTreeViewClickEvent.Edit(node.domainId)
                        is DeleteButton -> RuleTreeViewClickEvent.Delete(node.domainId)
                        else -> null
                    }?.let { event -> onClickListener?.invoke(event) }
                }
            }

            else -> pressedNode?.let { node ->
                if (RuleTreeUtils.isPointInPolygon(world.x, world.y, node.getPoints(tree.lookup))) return@let
                resetAllRipples()
                pressedNode = null
            }
        }

        return true
    }

    fun setOnClickListener(listener: (event: RuleTreeViewClickEvent) -> Unit) {
        this.onClickListener = listener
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

                // collapse other Spaces and RuleTreeIconNodes
                animate(
                    items = treeCopy.lookup.values.filter { node ->
                        (node is Space || node is RuleTreeIconNode) && node.domainId != domainId
                    },
                    range = { node -> node.scaleWidth to 0f },
                    onUpdate = { node, value -> node.alpha = value; node.scaleWidth = value },
                    onEnd = { node -> node.isVisible = false }
                )

                // expand Spaces and RuleTreeIconNodes for the current domainId
                animate(
                    items = treeCopy.groups.getValue(domainId)
                        .members(treeCopy)
                        .filter { node -> node is Space || node is RuleTreeIconNode },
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

        // collapse other Spaces and RuleTreeIconNodes
        tree.lookup.values
            .filter { node -> node is Space || node is RuleTreeIconNode }
            .forEach { node ->
                node.alpha = 0f
                node.scaleWidth = 0f
                node.isVisible = false
            }

        // expand Spaces and RuleTreeIconNodes for the current domainId
        tree.groups.getValue(domainId).members(tree)
            .filter { node -> node is Space || node is RuleTreeIconNode }
            .forEach { node ->
                node.alpha = 1f
                node.scaleWidth = 1f
                node.isVisible = true
            }

        invalidate()
    }


}