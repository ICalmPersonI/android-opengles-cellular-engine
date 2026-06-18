package com.calmperson.rule_registry.rule_view_fragment.impl

import android.content.Context
import android.os.Parcel
import android.os.Parcelable
import android.transition.ChangeBounds
import android.transition.Fade
import android.transition.TransitionManager
import android.transition.TransitionSet
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.view.marginBottom
import androidx.core.view.marginTop
import androidx.core.widget.addTextChangedListener
import com.calmperson.rule.RuleNode
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.NodeSelectorBottomSheetBinding
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.NodeSelectorBottomSheetItemBinding
import com.google.android.flexbox.FlexboxLayout
import com.google.android.material.bottomsheet.BottomSheetBehavior
import kotlin.reflect.KClass

class NodeSelectorBottomSheet @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    companion object {
        private val initNodes = RuleNode.Initialization::class.sealedSubclasses
        private val actionNodes = RuleNode.Action::class.sealedSubclasses
        private val conditionNodes = RuleNode.Condition::class.sealedSubclasses
    }

    private val transitionSet = TransitionSet().apply {
        addTransition(Fade())
        addTransition(ChangeBounds())
        ordering = TransitionSet.ORDERING_TOGETHER
        duration = 200L
    }

    private val binding = NodeSelectorBottomSheetBinding.inflate(LayoutInflater.from(context), this)
    private val items = hashMapOf<String, NodeSelectorBottomSheetItemBinding>()
    private val cache = hashMapOf<String, String>()

    private var onConfirmButtonClickListener: ((KClass<out RuleNode>) -> Unit)? = null
    private var onHideListener: (() -> Unit)? = null

    private var expandedItemId: String? = null
    private var bottomSheetBehavior: BottomSheetBehavior<NodeSelectorBottomSheet>? = null
    private var bottomSheetCallback: BottomSheetBehavior.BottomSheetCallback? = null

    init {
        orientation = VERTICAL

        isClickable = true
        isFocusable = true

        val inflater = LayoutInflater.from(context)

        fun createItem(`class`: KClass<out RuleNode>, parent: ViewGroup) {
            val name = `class`.simpleName!!

            val binding = NodeSelectorBottomSheetItemBinding.inflate(
                inflater, parent, true
            )

            binding.label.visibility = VISIBLE
            binding.textInputLayout.visibility = GONE
            binding.confirmButton.visibility = GONE

            binding.textInputLayout.hint = name
            binding.label.text = name

            binding.textInputEditText.addTextChangedListener { text ->
                cache[name] = text.toString()
            }

            binding.root.setOnClickListener {
                TransitionManager.beginDelayedTransition(this, transitionSet)
                expandedItemId = name
                expandItem(name)
            }
            binding.confirmButton.setOnClickListener { onConfirmButtonClickListener?.invoke(`class`) }

            items[name] = binding
        }

        initNodes.forEach { `class` ->
            createItem(`class`, binding.initializationNodesFlexbox)
        }

        actionNodes.forEach { `class` ->
            createItem(`class`, binding.actionNodesFlexbox)
        }

        conditionNodes.forEach { `class` ->
            createItem(`class`, binding.conditionNodesFlexbox)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()

        val behavior = BottomSheetBehavior.from(this)
        bottomSheetBehavior = behavior

        behavior.isFitToContents = false
        behavior.state = BottomSheetBehavior.STATE_HALF_EXPANDED

        binding.content.addOnLayoutChangeListener { view, _, _, _, _, _, _, _, _ ->
            val viewHeight = view.height + view.marginTop + view.marginBottom
            val parentHeight = (binding.root.parent as View).height.toFloat()

            val ratio = viewHeight / parentHeight
            if (ratio < 0.1f) {
                behavior.state = BottomSheetBehavior.STATE_HIDDEN
            } else if (ratio > 0.9) {
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
            } else {
                behavior.halfExpandedRatio = ratio
            }
        }

        val callback = object : BottomSheetBehavior.BottomSheetCallback() {
            override fun onStateChanged(bottomSheet: View, newState: Int) {
                when (newState) {
                    BottomSheetBehavior.STATE_EXPANDED -> { }
                    BottomSheetBehavior.STATE_COLLAPSED -> { }
                    BottomSheetBehavior.STATE_DRAGGING -> { }
                    BottomSheetBehavior.STATE_SETTLING -> { }
                    BottomSheetBehavior.STATE_HIDDEN -> { onHideListener?.invoke() }
                    BottomSheetBehavior.STATE_HALF_EXPANDED -> { }
                }
            }

            override fun onSlide(bottomSheet: View, slideOffset: Float) { }
        }
        behavior.addBottomSheetCallback(callback)
        bottomSheetCallback = callback
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        items.clear()
        cache.clear()
        onHideListener = null
        onConfirmButtonClickListener = null
        bottomSheetCallback?.let { bottomSheetBehavior?.removeBottomSheetCallback(it) }
        bottomSheetCallback = null
        bottomSheetBehavior = null
    }

    override fun onSaveInstanceState(): Parcelable {
        val superState = super.onSaveInstanceState()

        val savedState = SavedState(superState)

        savedState.expandedItemId = this.expandedItemId
        savedState.cache = HashMap(cache)

        return savedState
    }

    override fun onRestoreInstanceState(state: Parcelable?) {
        if (state !is SavedState) {
            super.onRestoreInstanceState(state)
            return
        }

        super.onRestoreInstanceState(state.superState)
        this.expandedItemId = state.expandedItemId

        post {
            this.expandedItemId?.let { id -> expandItem(id) }
            for ((key, value) in state.cache) {
                cache[key] = value
                items[key]?.textInputEditText?.setText(value)
            }
        }
    }

    fun show() {
        val behavior = BottomSheetBehavior.from(this)
        behavior.state = BottomSheetBehavior.STATE_HALF_EXPANDED
    }

    fun hide() {
        val behavior = BottomSheetBehavior.from(this)
        behavior.state = BottomSheetBehavior.STATE_HIDDEN
    }

    fun setOnHideBottomSheetListener(listener: () -> Unit) {
        onHideListener = listener
    }

    fun setOnConfirmButtonClickListener(listener: (KClass<out RuleNode>) -> Unit) {
        this.onConfirmButtonClickListener = listener
    }

    private fun expandItem(id: String) {
        closeAll()

        val item = items.getValue(id)

        item.root.layoutParams = item.root.layoutParams.apply {
            width = this@NodeSelectorBottomSheet.width
        }

        item.label.visibility = GONE
        item.textInputLayout.visibility = VISIBLE
        item.confirmButton.visibility = VISIBLE
    }

    private fun closeAll() {
        items.values.forEach { item ->
            item.root.layoutParams = item.root.layoutParams.apply {
                width = FlexboxLayout.LayoutParams.WRAP_CONTENT
            }

            item.label.visibility = VISIBLE
            item.textInputLayout.visibility = GONE
            item.confirmButton.visibility = GONE
        }
    }

    internal class SavedState : BaseSavedState {
        var expandedItemId: String? = null
        var cache = hashMapOf<String, String>()

        constructor(superState: Parcelable?) : super(superState)

        constructor(source: Parcel) : super(source) {
            expandedItemId = source.readString()

            val size = initNodes.size + actionNodes.size + conditionNodes.size
            cache = HashMap(size)
            repeat(size) {
                val key = source.readString() ?: ""
                val value = source.readString() ?: ""
                cache[key] = value
            }

        }

        override fun writeToParcel(out: Parcel, flags: Int) {
            super.writeToParcel(out, flags)

            out.writeString(expandedItemId)
            for ((key, value) in cache) {
                out.writeString(key)
                out.writeString(value)
            }
        }

        companion object {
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