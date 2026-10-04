package com.calmperson.cellular_field_fragment.draw_mode_panel

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.core.view.marginBottom
import androidx.core.view.marginTop
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.findViewTreeViewModelStoreOwner
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.calmperson.cellular_field_fragment.CellularFieldFragmentViewModel
import com.calmperson.cellular_field_fragment.bottom_sheet_panel.BottomSheetPanel
import com.calmperson.cellular_field_fragment.databinding.DrawModePanelBinding
import com.calmperson.cellular_field_fragment.draw_mode_panel.cell_state_struct.CellStateStructItemState
import com.calmperson.cellular_field_fragment.draw_mode_panel.cell_state_struct.CellStateStructRecyclerViewAdapter
import com.calmperson.resources.R
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.slider.Slider
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import com.google.android.material.divider.MaterialDividerItemDecoration

class DrawModePanel @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : BottomSheetPanel(context, attrs) {

    private val binding = DrawModePanelBinding.inflate(LayoutInflater.from(context), this)

    init {
        setupCellBrushSizeSlider()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()

        val lifecycleOwner = findViewTreeLifecycleOwner() ?: throw IllegalStateException()
        val viewModelStoreOwner = findViewTreeViewModelStoreOwner() ?: throw IllegalStateException()
        val parentViewModel = ViewModelProvider(viewModelStoreOwner)[CellularFieldFragmentViewModel::class.java]
        val panelViewModel = ViewModelProvider(viewModelStoreOwner)[DrawModePanelViewModel::class.java]

        val adapter = CellStateStructRecyclerViewAdapter { value, position ->
            panelViewModel.updateCellStateStructField(position, value)
        }
        setupCellStateStructRecyclerView(adapter)

        panelViewModel.cellStateStruct
            .flowWithLifecycle(lifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { items ->
                adapter.submitList(items)

                val colorScheme = parentViewModel.selectedRule.value?.colorScheme ?: return@onEach
                val color = colorScheme.get(*items.map(CellStateStructItemState::value).toIntArray()).argb()
                binding.colorView.setCardBackgroundColor(color)
            }.launchIn(lifecycleOwner.lifecycleScope)


        binding.cellBrushSizeSlider.addOnChangeListener { _, value, _ ->
            panelViewModel.setCellBrushSizeSliderValue(value)
        }
        panelViewModel.cellBrushSizeSliderValue
            .flowWithLifecycle(lifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { value ->
                scaleColorView()
                if (binding.cellBrushSizeSlider.value != value) {
                    binding.cellBrushSizeSlider.value = value
                }
            }.launchIn(lifecycleOwner.lifecycleScope)

    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        binding.cellStateStructRecyclerView.adapter = null
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        super.onLayout(changed, l, t, r, b)

        val behavior = BottomSheetBehavior.from(this)
        behavior.peekHeight = binding.peekPane.height + binding.peekPane.marginTop + binding.peekPane.marginBottom
    }

    fun setOnUndoButtonClickListener(listener: OnClickListener) {
        binding.undoButton.setOnClickListener(listener)
    }

    fun setOnRedoButtonClickListener(listener: OnClickListener) {
        binding.redoButton.setOnClickListener(listener)
    }

    private fun setupCellBrushSizeSlider() {
        binding.cellBrushSizeSlider.valueFrom = DrawModePanelViewModel.CELL_BRUSH_SIZE_SLIDER_VALUE_FROM
        binding.cellBrushSizeSlider.valueTo = DrawModePanelViewModel.CELL_BRUSH_SIZE_SLIDER_VALUE_TO
        binding.cellBrushSizeSlider.stepSize = DrawModePanelViewModel.CELL_BRUSH_SIZE_SLIDER_VALUE_STEP_SIZE
        binding.cellBrushSizeSlider.value = DrawModePanelViewModel.CELL_BRUSH_SIZE_SLIDER_VALUE_FROM
    }

    private fun scaleColorView() {
        val min = binding.cellBrushSizeSlider.valueFrom - 1
        val max = binding.cellBrushSizeSlider.valueTo
        val scaleFactor = ((binding.cellBrushSizeSlider.value - min) / (max - min))
        binding.colorView.scaleX = scaleFactor
        binding.colorView.scaleY = scaleFactor
    }

    private fun setupCellStateStructRecyclerView(adapter: RecyclerView.Adapter<*>) {
        binding.cellStateStructRecyclerView.adapter = adapter

        val divider = MaterialDividerItemDecoration(
            context, LinearLayoutManager.VERTICAL
        ).apply {
            dividerThickness = resources.getDimensionPixelSize(R.dimen.spacing_3xs)
            dividerColor = Color.TRANSPARENT
        }
        binding.cellStateStructRecyclerView.addItemDecoration(divider)
    }
}