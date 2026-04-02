package com.calmperson.cellular_field_fragment.cellular_field_context_panel.cellular_field_simulation_list_page

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.recyclerview.widget.GridLayoutManager
import com.calmperson.cellular_field_fragment.databinding.CellularFieldContextPanelSimulationListPageBinding

class SimulationListPage @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : FrameLayout(context, attrs) {

    private val binding = CellularFieldContextPanelSimulationListPageBinding.inflate(LayoutInflater.from(context), this, true)

    private val list = List(5) { i -> SimulationListPageRecyclerViewItem("Object №${i + 1}")}

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)

        val adapter = SimulationListPageRecyclerViewAdapter()
        val layoutManager = GridLayoutManager(context, 2).apply { orientation = GridLayoutManager.HORIZONTAL }
        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = layoutManager
        adapter.submitList(list)
    }
}