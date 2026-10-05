package com.calmperson.settings_fragment

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.annotation.StringRes
import androidx.transition.AutoTransition
import androidx.transition.TransitionManager
import com.calmperson.settings_fragment.databinding.SettingsItemBinding
import com.calmperson.settings_fragment.selector_item.SettingsItemOptionItem
import com.google.android.material.listitem.ListItemLayout

class SettingsItem @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : ListItemLayout(context, attrs) {

    companion object {
        private const val ANIMATION_DURATION = 200L
    }
    private val transition = AutoTransition().apply {
        duration = ANIMATION_DURATION
    }

    private val binding = SettingsItemBinding.inflate(LayoutInflater.from(context), this)

    private var options: List<SettingsItemOption> = run {
        val options = mutableListOf<SettingsItemOption>()

        val attrs = attrs ?: throw IllegalStateException()

        val typedArray = context.obtainStyledAttributes(
            attrs, R.styleable.SettingsItem, defStyleAttr, 0
        )
        try {
            val optionsCount = typedArray.getInteger(R.styleable.SettingsItem_options_count, 0)

            var i = 0
            while (i < optionsCount) {
                val item = SettingsItemOption(context)

                binding.expandableLayout.addView(item)
                options.add(item)

                i++
            }

        } finally {
            typedArray.recycle()
        }

        options.toList()
    }

    init {
        val divider = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(Color.TRANSPARENT)
            val spacing = resources.getDimensionPixelSize(com.calmperson.resources.R.dimen.spacing_3xs)
            setSize(0, spacing)
        }
        binding.expandableLayout.dividerDrawable = divider
        binding.expandableLayout.showDividers = LinearLayout.SHOW_DIVIDER_MIDDLE


        val attrs = attrs ?: throw IllegalStateException()

        val typedArray = context.obtainStyledAttributes(
            attrs, R.styleable.SettingsItem, defStyleAttr, 0
        )
        try {
            val title = typedArray.getString(R.styleable.SettingsItem_label)
            binding.label.text = title

            val position = typedArray.getInteger(R.styleable.SettingsItem_position, 0)
            val itemCount = typedArray.getInteger(R.styleable.SettingsItem_item_count, 0)
            updateAppearance(position, itemCount)
        } finally {
            typedArray.recycle()
        }
    }

    fun expand(root: ViewGroup) {
        TransitionManager.beginDelayedTransition(root, transition)
        binding.expandableLayout.visibility = VISIBLE
        binding.arrowIcon.animate().rotation(180f).setDuration(ANIMATION_DURATION).start()
    }

    fun collapse(root: ViewGroup) {
        TransitionManager.beginDelayedTransition(root, transition)
        binding.expandableLayout.visibility = GONE
        binding.arrowIcon.animate().rotation(0f).setDuration(ANIMATION_DURATION).start()
    }

    fun setLabel(@StringRes resId: Int) {
        binding.label.setText(resId)
    }

    fun setValue(@StringRes resId: Int) {
        binding.helpingText.setText(resId)
    }

    fun setValue(value: String) {
        binding.helpingText.text = value
    }

    fun setOnOptionClickListener(listener: (position: Int) -> Unit) {
        options.forEachIndexed { index, option ->
            option.setOnClickListener {
                listener.invoke(index)
            }
        }
    }

    fun updateOptions(states: List<SettingsItemOptionItem>) {
        if (states.size > options.size) throw IllegalStateException()

        val size = states.size
        var i = 0
        while (i < size) {
            val state = states[i]
            val option = options[i]

            option.setLabel(state.name.asString(context))
            option.isChecked(state.isChecked)
            option.updateAppearance(i, options.size)

            i++
        }

    }

}