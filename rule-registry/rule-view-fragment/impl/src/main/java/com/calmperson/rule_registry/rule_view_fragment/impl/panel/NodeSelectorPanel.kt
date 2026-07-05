package com.calmperson.rule_registry.rule_view_fragment.impl.panel

import android.content.Context
import android.graphics.Color
import android.os.Parcel
import android.os.Parcelable
import android.text.InputFilter
import android.transition.ChangeBounds
import android.transition.Fade
import android.transition.Slide
import android.transition.TransitionManager
import android.transition.TransitionSet
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import androidx.asynclayoutinflater.view.AsyncLayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.widget.addTextChangedListener
import com.calmperson.cellular_engine.rule.api.RuleNodeType
import com.calmperson.rule_registry.rule_view_fragment.impl.R
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.NodeSelectorPanelBinding
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.NodeSelectorPanelItemBinding
import com.google.android.flexbox.FlexboxLayout
import com.google.android.material.button.MaterialButton
import kotlin.collections.iterator
import kotlin.reflect.full.createInstance
import kotlin.toString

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

        private const val MAX_VALUE_LENGTH = 3
        private const val MAX_ARRAY_LENGTH = 10 * 2
    }

    private val binding = NodeSelectorPanelBinding.inflate(LayoutInflater.from(context), this)

    private val nodeTransitionSet = TransitionSet().apply {
        addTransition(Fade())
        addTransition(ChangeBounds())
        ordering = TransitionSet.ORDERING_TOGETHER
        duration = 200L
    }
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

    private val itemConstraintSet = ConstraintSet()

    private val sections = listOf(
        Section(binding.initializationNodesSectionButton, binding.initializationNodesFlexbox),
        Section(binding.actionNodesSectionButton, binding.actionNodesFlexbox),
        Section(binding.conditionNodesSectionButton, binding.conditionNodesFlexbox)
    )

    private val items = hashMapOf<RuleNodeType, NodeSelectorPanelItemBinding>()
    private val itemCache = hashMapOf<RuleNodeType, String>()

    private var onConfirmButtonClickListener: ((type: RuleNodeType, value: List<UByte>) -> Unit)? = null
    private var onHideListener: (() -> Unit)? = null

    private var selectedSectionId: Int = 0
    private var expandedItemType: RuleNodeType? = null

    init {
        isClickable = true
        isFocusable = true
        setBackgroundColor(Color.TRANSPARENT)

        binding.scrim.setOnClickListener { hide() }

        initSections()
        initSectionToggleButtonGroup()

        collapseAllItems()
        closeAllSections()
        openSection(0)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        items.clear()
        itemCache.clear()
        onHideListener = null
        onConfirmButtonClickListener = null
    }

    override fun onSaveInstanceState(): Parcelable {
        val superState = super.onSaveInstanceState()

        val savedState = SavedState(superState)

        savedState.selectedSectionId = this.selectedSectionId
        savedState.expandedItemType = this.expandedItemType
        savedState.cache = HashMap(itemCache)

        return savedState
    }

    override fun onRestoreInstanceState(state: Parcelable?) {
        if (state !is SavedState) {
            super.onRestoreInstanceState(state)
            return
        }

        super.onRestoreInstanceState(state.superState)
        this.selectedSectionId = state.selectedSectionId
        this.expandedItemType = state.expandedItemType

        post {
            closeAllSections()
            openSection(this.selectedSectionId)
            this.expandedItemType?.let { type -> collapseAllItems(); expandItem(type) }
            for ((key, value) in state.cache) {
                itemCache[key] = value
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

    private fun initSections() {
        val inflater = AsyncLayoutInflater(context)

        initNodes.forEach { type ->
            inflater.inflate(R.layout.node_selector_panel_item, binding.actionNodesFlexbox) { view, _, _ ->
                val item = createItem(type, view)
                binding.initializationNodesFlexbox.addView(item.root)
                items[type] = item
            }
        }

        actionNodes.forEach { type ->
            inflater.inflate(R.layout.node_selector_panel_item, binding.actionNodesFlexbox) { view, _, _ ->
                val item = createItem(type, view)
                binding.actionNodesFlexbox.addView(item.root)
                items[type] = item
            }
        }

        conditionNodes.forEach { type ->
            inflater.inflate(R.layout.node_selector_panel_item, binding.conditionNodesFlexbox) { view, _, _ ->
                val item = createItem(type, view)
                binding.conditionNodesFlexbox.addView(item.root)
                items[type] = item
            }
        }
    }

    private fun initSectionToggleButtonGroup() {
        fun onSectionClick(sectionId: Int) {
            TransitionManager.beginDelayedTransition(this, nodeTransitionSet)
            closeAllSections()
            selectedSectionId = sectionId
            openSection(sectionId)
        }

        binding.initializationNodesSectionButton.setOnClickListener { onSectionClick(0) }
        binding.actionNodesSectionButton.setOnClickListener { onSectionClick(1) }
        binding.conditionNodesSectionButton.setOnClickListener { onSectionClick(2) }
    }


    private fun openSection(index: Int) = sections[index].apply {
        button.isChecked = true

        flexBox.isFocusable = true
        flexBox.isClickable = true
        flexBox.visibility = VISIBLE
    }

    private fun closeAllSections() = sections.forEach { section ->
        section.button.isChecked = false

        section.flexBox.isFocusable = false
        section.flexBox.isClickable = false
        section.flexBox.visibility = GONE
    }

    private fun expandItem(type: RuleNodeType) {
        val item = items.getValue(type)

        item.root.layoutParams = item.root.layoutParams.apply {
            width = this@NodeSelectorPanel.width
        }

        itemConstraintSet.apply {
            clone(item.constraintLayout)

            setVisibility(R.id.label, ConstraintSet.GONE)

            clear(R.id.confirm_button, ConstraintSet.BASELINE)

            if (type.dataType == RuleNodeType.DataType.NONE) {
                setVisibility(R.id.node_name, ConstraintSet.VISIBLE)
                setVisibility(R.id.text_input_layout, ConstraintSet.GONE)
                setVisibility(R.id.confirm_button, ConstraintSet.VISIBLE)

                connect(
                    R.id.confirm_button,
                    ConstraintSet.BASELINE,
                    R.id.node_name,
                    ConstraintSet.BASELINE
                )
            } else {
                setVisibility(R.id.node_name, ConstraintSet.GONE)
                setVisibility(R.id.text_input_layout, ConstraintSet.VISIBLE)
                setVisibility(R.id.confirm_button, ConstraintSet.VISIBLE)

                connect(
                    R.id.confirm_button,
                    ConstraintSet.BASELINE,
                    R.id.text_input_layout,
                    ConstraintSet.BASELINE
                )
            }

            applyTo(item.constraintLayout)
        }
    }

    private fun collapseAllItems() = items.values.forEach { item ->
        item.root.layoutParams = item.root.layoutParams.apply {
            width = FlexboxLayout.LayoutParams.WRAP_CONTENT
        }

        item.label.visibility = VISIBLE
        item.nodeName.visibility = GONE
        item.textInputLayout.visibility = GONE
        item.confirmButton.visibility = GONE
    }

    private fun createItem(
        type: RuleNodeType,
        view: View,
    ) = NodeSelectorPanelItemBinding.bind(view).apply {
        val isArrayType = type.dataType == RuleNodeType.DataType.ARRAY

        label.visibility = VISIBLE
        nodeName.visibility = GONE
        textInputLayout.visibility = GONE
        confirmButton.visibility = GONE


        label.text = type.name
        nodeName.text = type.name
        textInputLayout.hint = type.name
        textInputLayout.isCounterEnabled = true
        textInputLayout.counterMaxLength = if (isArrayType) MAX_ARRAY_LENGTH else MAX_VALUE_LENGTH
        textInputEditText.filters = arrayOf(InputFilter.LengthFilter(textInputLayout.counterMaxLength))


        val helperTextRes = if (isArrayType) com.calmperson.resources.R.string.input_hint_array
        else com.calmperson.resources.R.string.input_hint_digits
        textInputLayout.helperText = context.getString(helperTextRes)

        textInputEditText.addTextChangedListener { text ->
            itemCache[type] = text.toString()
        }

        root.setOnClickListener {
            TransitionManager.beginDelayedTransition(
                this@NodeSelectorPanel,
                nodeTransitionSet
            )
            expandedItemType = type
            collapseAllItems()
            expandItem(type)
        }

        confirmButton.setOnClickListener {
            val inputText = textInputEditText.text?.toString().orEmpty()

            if (validateInput(type, inputText)) {
                textInputLayout.error = null
                textInputLayout.isErrorEnabled = false
                onConfirmButtonClickListener?.invoke(type, mapInput(type, inputText))
            } else {
                val errorMessageRes = if (isArrayType) com.calmperson.resources.R.string.error_array_invalid_format else com.calmperson.resources.R.string.error_digits_out_of_range
                textInputLayout.isErrorEnabled = true
                textInputLayout.error = context.getString(errorMessageRes)
            }
        }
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
        var selectedSectionId: Int = 0
        var expandedItemType: RuleNodeType? = null
        var cache = hashMapOf<RuleNodeType, String>()

        constructor(superState: Parcelable?) : super(superState)

        constructor(source: Parcel) : super(source) {
            selectedSectionId = source.readInt()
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

            out.writeInt(selectedSectionId)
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