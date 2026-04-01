package com.calmperson.cellular_field_fragment.cell_state_picker

import android.animation.ArgbEvaluator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.recyclerview.widget.GridLayoutManager
import com.calmperson.cellular_field_fragment.R
import com.calmperson.cellular_field_fragment.databinding.CellStatePickerBinding
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable.Companion.STATES_NUMBER

class CellStatePicker @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : FrameLayout(context, attrs) {

    private val binding = CellStatePickerBinding.inflate(LayoutInflater.from(context), this)
    private val adapter: CellStatePickerRecyclerViewAdapter
    private lateinit var layoutManager: GridLayoutManager
    private val items = MutableList(STATES_NUMBER) { stateId -> CellStatePickerRecyclerViewItem(stateId.toUByte(), Color.WHITE) }

    init {
        this.adapter = CellStatePickerRecyclerViewAdapter(items)
        binding.recyclerView.adapter = adapter
        binding.recyclerView.post {
            val itemWidth = context.resources.getDimension(R.dimen.clickable_item_default_size)
            val spanCount =  binding.recyclerView.width / itemWidth
            layoutManager = GridLayoutManager(context, 2)//spanCount.toInt())
            binding.recyclerView.layoutManager = layoutManager
        }
    }

    fun setOnItemClickListener(click: (cellStateId: UByte) -> Unit) {
        adapter.setOnItemClickLister(click)
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setColors(startColor: Int, endColor: Int) {
        val eval = ArgbEvaluator()
        for (i in 0 until STATES_NUMBER) {
            val fraction = i.toFloat() / (STATES_NUMBER - 1)
            items[i] = items[i].copy(
                color = eval.evaluate(fraction, startColor, endColor) as Int
            )
        }
        adapter.notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setColor(cellStateId: UByte, color: Int) {
        items[cellStateId.toInt()] = items[cellStateId.toInt()].copy(color = color)
        adapter.notifyDataSetChanged()
    }

}