package com.calmperson.cellular_field_fragment

import android.util.Log
import androidx.databinding.BindingAdapter
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.calmperson.cellular_field_fragment.cell_state_picker.CellStatePickerItem
import com.google.android.material.slider.Slider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

object DataBindingAdapters {

    private val TAG = DataBindingAdapters::class.simpleName

    @JvmStatic
    @BindingAdapter("bindStateFlow")
    fun bindStateFlow(slider: Slider, stateFlow: MutableStateFlow<Int>) {
        slider.addOnChangeListener { _: Slider?, value: Float, _: Boolean ->
            stateFlow.value = value.toInt()
        }

        val viewLifecycleOwner = slider.findViewTreeLifecycleOwner()?.lifecycleScope
        viewLifecycleOwner?.let { owner ->
            stateFlow.onEach { value ->
                if (slider.value.toInt() != value) {
                    slider.value = value.toFloat()
                }
            }.catch {
                Log.e(TAG, "", it)
            }.launchIn(owner)
        } ?: run {
            throw IllegalStateException("ViewLifecycleOwner is null")
        }

    }


    @JvmStatic
    @BindingAdapter("bindStateFlow")
    fun bindStateFlow(view: CellStatePickerItem, stateFlow: MutableStateFlow<Pair<Int, Int>>) {
        val viewLifecycleOwner = view.findViewTreeLifecycleOwner()?.lifecycleScope
        viewLifecycleOwner?.let { owner ->
            stateFlow.onEach { value ->
                val (state, color) = value
                view.setValue(state)
                view.setColor(color)
            }.catch {
                Log.e(TAG, "", it)
            }.launchIn(owner)
        } ?: run {
            throw IllegalStateException("ViewLifecycleOwner is null")
        }

    }

}