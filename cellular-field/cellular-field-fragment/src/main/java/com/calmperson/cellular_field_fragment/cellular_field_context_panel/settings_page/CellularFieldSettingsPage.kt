package com.calmperson.cellular_field_fragment.cellular_field_context_panel.settings_page

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.core.widget.NestedScrollView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.calmperson.resources.R
import com.calmperson.cellular_field_fragment.databinding.CellularFieldContextPanelSettingsPageBinding
import com.google.android.material.slider.Slider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class CellularFieldSettingsPage @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : NestedScrollView(context, attrs) {

    companion object {
        private val TAG = CellularFieldSettingsPage::class.simpleName
    }

    private val binding = CellularFieldContextPanelSettingsPageBinding.inflate(LayoutInflater.from(context), this)

    init {
        isFillViewport = true
        isVerticalScrollBarEnabled = true
        clipToPadding = false
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)

        val top = context.resources.getDimensionPixelSize(R.dimen.spacing_section)
        val start = context.resources.getDimensionPixelSize(R.dimen.spacing_screen_horizontal)
        val end = context.resources.getDimensionPixelSize(R.dimen.spacing_screen_horizontal)
        val bottom = context.resources.getDimensionPixelSize(R.dimen.spacing_section)
        setPadding(start, top, end, bottom)

        binding.slider.valueFrom = 1f
        binding.slider.valueTo = 10f
        binding.slider.stepSize = 1f
        binding.slider.value = 1f
    }

    private var _lifecycleOwner: LifecycleOwner? = null
    private val lifecycleOwner: LifecycleOwner
        get() = _lifecycleOwner ?: throw IllegalStateException()

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        this._lifecycleOwner = findViewTreeLifecycleOwner()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        this._lifecycleOwner = null
    }

    fun bindCellularFieldProcessorFrequencyStateFlow(stateFlow: MutableStateFlow<Float>) {
        val slider = binding.slider
        slider.addOnChangeListener { _: Slider?, value: Float, _: Boolean ->
            stateFlow.value = value
        }

        post {
            stateFlow
                .flowWithLifecycle(lifecycleOwner.lifecycle, Lifecycle.State.STARTED)
                .onEach { value ->
                    if (slider.value == value) return@onEach
                    slider.value = value
                }.launchIn(lifecycleOwner.lifecycleScope)
        }
    }

    fun bindShowFramesSwitch(stateFlow: MutableStateFlow<Boolean>) {
        val switch = binding.showFramesSwitch
        switch.setOnCheckedChangeListener { _, isChecked ->
            stateFlow.value = isChecked
        }

        post {
            stateFlow
                .flowWithLifecycle(lifecycleOwner.lifecycle, Lifecycle.State.STARTED)
                .onEach { value ->
                    if (switch.isChecked == value) return@onEach
                    switch.isChecked = value
                }.launchIn(lifecycleOwner.lifecycleScope)
        }
    }

    fun bindShowGridSwitch(stateFlow: MutableStateFlow<Boolean>) {
        val switch = binding.showGridSwitch
        switch.setOnCheckedChangeListener { _, isChecked ->
            stateFlow.value = isChecked
        }

        post {
            stateFlow
                .flowWithLifecycle(lifecycleOwner.lifecycle, Lifecycle.State.STARTED)
                .onEach { value ->
                    if (switch.isChecked == value) return@onEach
                    switch.isChecked = value
                }.launchIn(lifecycleOwner.lifecycleScope)
        }
    }

    fun bindShowDebugInfoSwitch(stateFlow: MutableStateFlow<Boolean>) {
        val switch = binding.showDebugInfoSwitch
        switch.setOnCheckedChangeListener { _, isChecked ->
            stateFlow.value = isChecked
        }

        post {
            stateFlow
                .flowWithLifecycle(lifecycleOwner.lifecycle, Lifecycle.State.STARTED)
                .onEach { value ->
                    if (switch.isChecked == value) return@onEach
                    switch.isChecked = value
                }.launchIn(lifecycleOwner.lifecycleScope)
        }
    }

}