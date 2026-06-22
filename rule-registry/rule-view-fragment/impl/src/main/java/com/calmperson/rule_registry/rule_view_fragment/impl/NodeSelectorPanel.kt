package com.calmperson.rule_registry.rule_view_fragment.impl

import android.content.Context
import android.graphics.Color
import android.os.Parcel
import android.os.Parcelable
import android.transition.ChangeBounds
import android.transition.Fade
import android.transition.Slide
import android.transition.TransitionManager
import android.transition.TransitionSet
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.widget.addTextChangedListener
import com.calmperson.cellular_engine.rule.api.RuleNodeType
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.NodeSelectorPanelBinding
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.NodeSelectorPanelItemBinding
import com.google.android.flexbox.FlexboxLayout
import com.google.android.material.button.MaterialButton
import kotlin.reflect.full.createInstance

class NodeSelectorPanel @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private class Section(
        val button: MaterialButton,
        val flexBox: FlexboxLayout
    )

    companion object {

        private val initNodes = RuleNodeType.Initialization::class.sealedSubclasses.map { it.createInstance() }
        private val actionNodes = RuleNodeType.Action::class.sealedSubclasses.map { it.createInstance() }
        private val conditionNodes = RuleNodeType.Condition::class.sealedSubclasses.map { it.createInstance() }

        private val ARRAY_REGEX = Regex("^\\d+(,\\d+)*$")
    }

    private val nodeTransitionSet = TransitionSet().apply {
        addTransition(Fade())
        addTransition(ChangeBounds())
        ordering = TransitionSet.ORDERING_TOGETHER
        duration = 200L
    }

    private val binding = NodeSelectorPanelBinding.inflate(LayoutInflater.from(context), this)

    private val panelTransition = TransitionSet().apply {
        ordering = TransitionSet.ORDERING_TOGETHER
        duration = 300

        val scrimFade = Fade().apply {
            addTarget(binding.scrim)
        }
        addTransition(scrimFade)

        val panelSlide = Slide(Gravity.BOTTOM).apply {
            addTarget(binding.content)
        }
        addTransition(panelSlide)
    }

    private val items = hashMapOf<RuleNodeType, NodeSelectorPanelItemBinding>()
    private val cache = hashMapOf<RuleNodeType, String>()

    private var onConfirmButtonClickListener: ((type: RuleNodeType, value: List<UByte>) -> Unit)? = null
    private var onHideListener: (() -> Unit)? = null

    private var expandedItemType: RuleNodeType? = null

    private val sections = listOf(
        Section(binding.initializationNodesSectionButton, binding.initializationNodesFlexbox),
        Section(binding.actionNodesSectionButton, binding.actionNodesFlexbox),
        Section(binding.conditionNodesSectionButton, binding.conditionNodesFlexbox)
    )

    init {
        isClickable = true
        isFocusable = true
        setBackgroundColor(Color.TRANSPARENT)

        binding.scrim.setOnClickListener {
            hide()
        }

        val inflater = LayoutInflater.from(context)
        initNodes.forEach { type ->
            createItem(type, inflater, binding.initializationNodesFlexbox)
        }

        actionNodes.forEach { type ->
            createItem(type, inflater, binding.actionNodesFlexbox)
        }

        conditionNodes.forEach { type ->
            createItem(type, inflater, binding.conditionNodesFlexbox)
        }

        binding.initializationNodesSectionButton.setOnClickListener {
            TransitionManager.beginDelayedTransition(this, nodeTransitionSet)
            closeAllSections()
            openSection(0)
        }

        binding.actionNodesSectionButton.setOnClickListener {
            TransitionManager.beginDelayedTransition(this, nodeTransitionSet)
            closeAllSections()
            openSection(1)
        }

        binding.conditionNodesSectionButton.setOnClickListener {
            TransitionManager.beginDelayedTransition(this, nodeTransitionSet)
            closeAllSections()
            openSection(2)
        }

        closeAllSections()
        openSection(0)
    }

    private fun openSection(index: Int) {
        sections[index].apply {
            button.isChecked = true

            flexBox.isFocusable = true
            flexBox.isClickable = true
            flexBox.visibility = VISIBLE
        }
    }

    private fun closeAllSections() {
        sections.forEach { section ->
            section.button.isChecked = false

            section.flexBox.isFocusable = false
            section.flexBox.isClickable = false
            section.flexBox.visibility = GONE
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        items.clear()
        cache.clear()
        onHideListener = null
        onConfirmButtonClickListener = null
    }

    override fun onSaveInstanceState(): Parcelable {
        val superState = super.onSaveInstanceState()

        val savedState = SavedState(superState)

        savedState.expandedItemType = this.expandedItemType
        savedState.cache = HashMap(cache)

        return savedState
    }

    override fun onRestoreInstanceState(state: Parcelable?) {
        if (state !is SavedState) {
            super.onRestoreInstanceState(state)
            return
        }

        super.onRestoreInstanceState(state.superState)
        this.expandedItemType = state.expandedItemType

        post {
            this.expandedItemType?.let { type -> expandItem(type) }
            for ((key, value) in state.cache) {
                cache[key] = value
                items[key]?.textInputEditText?.setText(value)
            }
        }
    }

    fun show() {
        TransitionManager.beginDelayedTransition(this, panelTransition)
        binding.scrim.visibility = VISIBLE
        binding.content.visibility = VISIBLE

        isClickable = true
        isFocusable = true
    }

    fun hide() {
        findFocus()?.clearFocus()

        TransitionManager.beginDelayedTransition(this, panelTransition)
        binding.scrim.visibility = GONE
        binding.content.visibility = GONE

        isClickable = false
        isFocusable = false
    }

    fun setOnHideBottomSheetListener(listener: () -> Unit) {
        onHideListener = listener
    }

    fun setOnConfirmButtonClickListener(listener: (type: RuleNodeType, value: List<UByte>) -> Unit) {
        this.onConfirmButtonClickListener = listener
    }

    private fun expandItem(type: RuleNodeType) {
        closeAll()

        val item = items.getValue(type)

        item.root.layoutParams = item.root.layoutParams.apply {
            width = this@NodeSelectorPanel.width
        }

        val set = ConstraintSet()
        set.clone(item.constraintLayout)

        set.setVisibility(R.id.label, ConstraintSet.GONE)

        set.clear(R.id.confirm_button, ConstraintSet.BASELINE)

        if (type.dataType == RuleNodeType.DataType.NONE) {
            set.setVisibility(R.id.node_name, ConstraintSet.VISIBLE)
            set.setVisibility(R.id.text_input_layout, ConstraintSet.GONE)
            set.setVisibility(R.id.confirm_button, ConstraintSet.VISIBLE)

            set.connect(
                R.id.confirm_button,
                ConstraintSet.BASELINE,
                R.id.node_name,
                ConstraintSet.BASELINE
            )
        } else {
            set.setVisibility(R.id.node_name, ConstraintSet.GONE)
            set.setVisibility(R.id.text_input_layout, ConstraintSet.VISIBLE)
            set.setVisibility(R.id.confirm_button, ConstraintSet.VISIBLE)

            set.connect(
                R.id.confirm_button,
                ConstraintSet.BASELINE,
                R.id.text_input_layout,
                ConstraintSet.BASELINE
            )
        }

        set.applyTo(item.constraintLayout)
    }

    private fun closeAll() {
        items.values.forEach { item ->
            item.root.layoutParams = item.root.layoutParams.apply {
                width = FlexboxLayout.LayoutParams.WRAP_CONTENT
            }

            item.label.visibility = VISIBLE
            item.nodeName.visibility = GONE
            item.textInputLayout.visibility = GONE
            item.confirmButton.visibility = GONE
        }
    }

    private fun createItem(type: RuleNodeType, inflater: LayoutInflater, parent: ViewGroup) {
        val binding = NodeSelectorPanelItemBinding.inflate(
            inflater, parent, true
        )

        binding.label.visibility = VISIBLE
        binding.nodeName.visibility = GONE
        binding.textInputLayout.visibility = GONE
        binding.confirmButton.visibility = GONE

        binding.label.text = type.name
        binding.nodeName.text = type.name
        binding.textInputLayout.hint = type.name

        val helperTextRes = if (type.dataType == RuleNodeType.DataType.ARRAY) {
            com.calmperson.resources.R.string.input_hint_array
        } else {
            com.calmperson.resources.R.string.input_hint_digits
        }
        binding.textInputLayout.helperText = context.getString(helperTextRes)

        binding.textInputEditText.addTextChangedListener { text ->
            cache[type] = text.toString()
        }

        binding.root.setOnClickListener {
            TransitionManager.beginDelayedTransition(this, nodeTransitionSet)
            expandedItemType = type
            expandItem(type)
        }

        binding.confirmButton.setOnClickListener {
            val inputText = binding.textInputEditText.text?.toString().orEmpty()

            if (validateInput(type, inputText)) {
                binding.textInputLayout.error = null
                binding.textInputLayout.isErrorEnabled = false

                onConfirmButtonClickListener?.invoke(type, mapInput(type, inputText))
            } else {
                val errorMessageRes = if (type.dataType == RuleNodeType.DataType.ARRAY) {
                    com.calmperson.resources.R.string.error_array_invalid_format
                } else {
                    com.calmperson.resources.R.string.error_digits_out_of_range
                }

                binding.textInputLayout.isErrorEnabled = true
                binding.textInputLayout.error = context.getString(errorMessageRes)
            }
        }

        items[type] = binding
    }

    private fun validateInput(type: RuleNodeType, text: String): Boolean = when (type.dataType) {
        RuleNodeType.DataType.ARRAY -> ARRAY_REGEX.matches(text)
        RuleNodeType.DataType.VALUE -> try {
            val value = text.toInt()
            value in 0..255
        } catch (_: NumberFormatException) {
            false
        }
        RuleNodeType.DataType.NONE -> true
    }

    private fun mapInput(type: RuleNodeType, text: String): List<UByte> = when (type.dataType) {
        RuleNodeType.DataType.ARRAY -> text.split(',').map { it.toUByte() }
        RuleNodeType.DataType.VALUE -> listOf(text.toUByte())
        RuleNodeType.DataType.NONE -> emptyList()
    }

    internal class SavedState : BaseSavedState {
        var expandedItemType: RuleNodeType? = null
        var cache = hashMapOf<RuleNodeType, String>()

        constructor(superState: Parcelable?) : super(superState)

        constructor(source: Parcel) : super(source) {
            expandedItemType = source.readString()?.let(RuleNodeType::fromName)

            val size = initNodes.size + actionNodes.size + conditionNodes.size
            cache = HashMap(size)
            repeat(size) {
                val key = source.readString()?.let(RuleNodeType::fromName) ?: return@repeat
                val value = source.readString() ?: return@repeat
                cache[key] = value
            }

        }

        override fun writeToParcel(out: Parcel, flags: Int) {
            super.writeToParcel(out, flags)

            out.writeString(expandedItemType?.name)
            for ((key, value) in cache) {
                out.writeString(key.name)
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