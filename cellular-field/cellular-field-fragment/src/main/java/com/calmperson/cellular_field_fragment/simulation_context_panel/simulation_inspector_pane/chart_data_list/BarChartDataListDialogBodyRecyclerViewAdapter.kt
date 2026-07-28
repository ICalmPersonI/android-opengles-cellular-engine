package com.calmperson.cellular_field_fragment.simulation_context_panel.simulation_inspector_pane.chart_data_list

import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.calmperson.cellular_field_fragment.simulation_context_panel.simulation_inspector_pane.bar_chart.SimulationInspectorPaneBarChartData
import com.calmperson.resources.R
import com.calmperson.resources.TwoLineListItem

class BarChartDataListDialogBodyRecyclerViewAdapter :
    ListAdapter<SimulationInspectorPaneBarChartData, BarChartDataListDialogBodyRecyclerViewAdapter.VH>(
        diffUtil
    ) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = TwoLineListItem(parent.context).apply {
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        }
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = currentList[position]
        holder.bind(item)
    }

    companion object {
        val diffUtil =
            object : DiffUtil.ItemCallback<SimulationInspectorPaneBarChartData>() {
                override fun areItemsTheSame(
                    oldItem: SimulationInspectorPaneBarChartData,
                    newItem: SimulationInspectorPaneBarChartData
                ): Boolean = oldItem == newItem

                override fun areContentsTheSame(
                    oldItem: SimulationInspectorPaneBarChartData,
                    newItem: SimulationInspectorPaneBarChartData
                ): Boolean = oldItem == newItem
            }
    }

    class VH(
        val view: TwoLineListItem
    ) : RecyclerView.ViewHolder(view) {

        fun bind(item: SimulationInspectorPaneBarChartData) {
            view.isFocusable = true
            view.isClickable = false

            val title = view.context.getString(R.string.simulation_inspector_pane_chart_text_view_item_title, item.state.toInt())
            val content = view.context.getString(R.string.simulation_inspector_pane_chart_text_view_item_content, item.value, item.percentage * 100f)

            view.setTwoLineListItem_title(title)
            view.setTwoLineListItem_content(content)
        }

    }
}