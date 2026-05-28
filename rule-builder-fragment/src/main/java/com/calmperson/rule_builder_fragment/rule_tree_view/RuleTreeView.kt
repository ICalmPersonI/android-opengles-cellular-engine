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
import com.calmperson.rule_builder_fragment.rule_tree_view.tree.RuleTreeLayoutManager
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
import kotlin.collections.map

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

    private val treeLayoutManager = RuleTreeLayoutManager()

    private val treeRenderer = RuleTreeRenderer(
        context = context,
        colorMask = treeColorMask,
        projMat = treeProjMat,
        treeLayoutManager = treeLayoutManager,
        treeMetrics = treeMetrics,
        treePaint = treePaint,
        textPaint = textPaint
    )

    private val nodeMeasurer = object : RuleTree.NodeMeasurer {

        override fun measureWidth(text: String?): Float {
            val nodeMetrics = treeMetrics.nodeMetrics
            return text?.let {
                nodeMetrics.paddingStart + nodeMetrics.paddingEnd + textPaint.measureText(it)
            } ?: run {
                nodeMetrics.paddingStart + nodeMetrics.paddingEnd + nodeMetrics.defaultWidth
            }
        }

        override fun measureHeight(text: String?): Float {
            val nodeMetrics = treeMetrics.nodeMetrics
            return nodeMetrics.paddingTop + nodeMetrics.paddingBottom + nodeMetrics.defaultHeight
        }

    }

    private var ruleTree: RuleTree = RuleTree(
        rule = null,
        context = context,
        nodeMeasurer = nodeMeasurer,
    )

    fun update(rule: Rule?) {
        val old = ruleTree
        val new = RuleTree(
            rule = rule,
            context = context,
            nodeMeasurer = nodeMeasurer
        )

        val diff = RuleTreeUtils.computeDiff(
            old = old.groups.keys,
            new = new.groups.keys
        )

        val oldCopy = old.copy()
        val newCopy = new.copy()

        treeLayoutManager.layoutTree(oldCopy.tree, treeMetrics.verticalGap)
        treeLayoutManager.layoutTree(newCopy.tree, treeMetrics.verticalGap)


        val transition = buildTransition {

            setSnapshot(oldCopy)
            parallel {
                animate(
                    items = diff.removed.asSequence()
                        .map { domainId -> oldCopy.groups[domainId]?.members }
                        .filterNotNull()
                        .flatMap { group -> group.map { oldCopy.lookup[it] } }
                        .filterNotNull()
                        .toList(),
                    range = { node -> node.scaleWidth to 0f },
                    onUpdate = { node, value ->
                        node.alpha = value
                        node.scaleWidth = value
                    },
                    onEnd = { node -> node.isVisible = false }
                )

            }

            for (id in diff.added) {
                newCopy.groups[id]?.members?.forEach { id ->
                    val node = newCopy.lookup[id] ?: return@forEach
                    node.scaleWidth = 0f
                    node.alpha = 0f
                    node.isVisible = false
                }
            }

            for (id in diff.unchanged) {
                val newGroup = newCopy.groups[id]?.members?.map(newCopy.lookup::getValue)
                val oldGroup = oldCopy.groups[id]?.members?.map(oldCopy.lookup::getValue)

                if (newGroup == null || oldGroup == null || newGroup.size != oldGroup.size) {
                    throw IllegalStateException()
                }

                val size = oldGroup.size
                for (i in 0 until size) {
                    oldGroup[i].applyTo(newGroup[i])
                }
            }

            setSnapshot(newCopy)
            parallel {
                animate(
                    items = diff.added.asSequence()
                        .map { domainId -> newCopy.groups[domainId]?.members }
                        .filterNotNull()
                        .flatMap { group -> group.map { newCopy.lookup[it] } }
                        .filterNotNull()
                        .filter { node -> node is RuleTreeTextNode }
                        .toList(),
                    range = { node -> node.scaleWidth to 1f },
                    onStart = { node -> node.isVisible = true },
                    onUpdate = { node, value ->
                        node.alpha = value
                        node.scaleWidth = value
                    }
                )

                val newNodes = diff.unchanged
                    .mapNotNull { domainId -> newCopy.groups[domainId]?.members }
                    .flatMap { group -> group.map { newCopy.lookup[it] } }
                    .filterNotNull()

                val oldNodes = diff.unchanged
                    .mapNotNull { domainId -> oldCopy.groups[domainId]?.members }
                    .flatMap { group -> group.map { oldCopy.lookup[it] } }
                    .filterNotNull()

                val newToOld = newNodes.zip(oldNodes)
                    .associate { (new, old) -> new.instanceId to old.instanceId }

                animate(
                    items = diff.unchanged.asSequence()
                        .map { domainId -> newCopy.groups[domainId]?.members }
                        .filterNotNull()
                        .flatMap { group -> group.map { newCopy.lookup[it] } }
                        .filterNotNull()
                        .toList(),
                    range = { node ->
                        val old = oldCopy.lookup.getValue(newToOld.getValue(node.instanceId)).level
                        val new = node.level

                        val endScale = 1f
                        val startScale = if (new != 0f) old / new else 0f

                        startScale to endScale
                    },
                    onUpdate = { node, value -> node.scaleLevel = value }
                )
            }

        }
        transitionExecutor.execute(transition)

        // commit changes

        for (id in diff.unchanged) {
            val newGroup = new.groups[id]?.members?.map(new.lookup::getValue)
            val oldGroup = old.groups[id]?.members?.map(old.lookup::getValue)

            if (newGroup == null || oldGroup == null || newGroup.size != oldGroup.size) {
                throw IllegalStateException()
            }

            val size = oldGroup.size
            for (i in 0 until size) {
                oldGroup[i].applyTo(newGroup[i])
            }
        }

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
                if (RuleTreeUtils.isPointInPolygon(world.x, world.y, node.getBounds(tree.lookup))) return@let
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
                    items = treeCopy.lookup[node.instanceId]?.let { listOf(it) } ?: emptyList(),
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
                    items = treeCopy.lookup.values.filter { node -> (node is Space || node is RuleTreeIconNode) && node.domainId != domainId },
                    range = { node -> node.scaleWidth to 0f },
                    onUpdate = { node, value -> node.alpha = value; node.scaleWidth = value },
                    onEnd = { node -> node.isVisible = false }
                )

                // expand Spaces and RuleTreeIconNodes for the current domainId
                animate(
                    items = treeCopy.groups[domainId]?.members
                        ?.mapNotNull { instanceId -> treeCopy.lookup[instanceId] }
                        ?.filter { node -> node is Space || node is RuleTreeIconNode }
                        ?: throw IllegalStateException(),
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
            .filter { node -> (node is Space || node is RuleTreeIconNode) && node.isVisible }
            .forEach { node ->
                node.alpha = 0f
                node.scaleWidth = 0f
                node.isVisible = false
            }

        // expand Spaces and RuleTreeIconNodes for the current domainId
        tree.groups[domainId]?.members
            ?.mapNotNull { instanceId -> tree.lookup[instanceId] }
            ?.filter { node -> node is Space || node is RuleTreeIconNode }
            ?.forEach { node ->
                node.alpha = 1f
                node.scaleWidth = 1f
                node.isVisible = true
            }

        invalidate()
    }


}