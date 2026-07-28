package com.calmperson.cellular_field_fragment.simulation_context_panel.simulation_inspector_pane.chart_data_list

import android.content.Context
import android.util.AttributeSet
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.calmperson.cellular_field_fragment.simulation_context_panel.simulation_inspector_pane.bar_chart.SimulationInspectorPaneBarChartData
import com.calmperson.resources.R
import com.google.android.material.card.MaterialCardView

class BarChartDataListDialogBody @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {


    private val adapter = BarChartDataListDialogBodyRecyclerViewAdapter()

    init {
        val recyclerView = RecyclerView(context).apply {
            this.adapter = this@BarChartDataListDialogBody.adapter
            this.layoutManager = LinearLayoutManager(context)
            this.layoutParams = LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.MATCH_PARENT
            )
        }

        val horizontalScrollView = HorizontalScrollView(context).apply {
            isFillViewport = true
        }

        horizontalScrollView.addView(recyclerView)

        val cardView = MaterialCardView(context).apply {
            addView( horizontalScrollView)
            layoutParams = LayoutParams(
                LayoutParams.MATCH_PARENT,
                LayoutParams.WRAP_CONTENT
            )
        }
        addView(cardView)

        val padding = resources.getDimensionPixelSize(R.dimen.spacing_content)
        setPadding(padding, padding, padding, 0)
    }

    fun setData(data: List<SimulationInspectorPaneBarChartData>) {
        adapter.submitList(data)
    }

}