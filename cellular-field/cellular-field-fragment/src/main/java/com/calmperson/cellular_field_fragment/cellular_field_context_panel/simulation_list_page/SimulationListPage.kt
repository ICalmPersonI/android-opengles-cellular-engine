package com.calmperson.cellular_field_fragment.cellular_field_context_panel.simulation_list_page

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.calmperson.cellular_field_fragment.databinding.CellularFieldContextPanelSimulationListPageBinding
import com.calmperson.resources.R

class SimulationListPage @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : FrameLayout(context, attrs) {

    private val binding = CellularFieldContextPanelSimulationListPageBinding.inflate(LayoutInflater.from(context), this, true)

    private val adapter = SimulationListPageRecyclerViewAdapter()

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)

        binding.recyclerView.apply {
            val top = context.resources.getDimensionPixelSize(R.dimen.spacing_section)
            val start = context.resources.getDimensionPixelSize(R.dimen.spacing_screen_horizontal)
            val end = context.resources.getDimensionPixelSize(R.dimen.spacing_screen_horizontal)
            val bottom = context.resources.getDimensionPixelSize(R.dimen.spacing_section)
            setPadding(start, top, end, bottom)
            clipToPadding = false
        }

        val layoutManager = LinearLayoutManager(context).apply { orientation = GridLayoutManager.VERTICAL }
        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = layoutManager
    }

    fun submitList(list: List<SimulationListPageRecyclerViewItem>) {
        adapter.submitList(list)
    }

    fun setOnItemClickListener(listener: (simulationId: Long) -> Unit) {
        adapter.setOnItemClickListener(listener)
    }

}