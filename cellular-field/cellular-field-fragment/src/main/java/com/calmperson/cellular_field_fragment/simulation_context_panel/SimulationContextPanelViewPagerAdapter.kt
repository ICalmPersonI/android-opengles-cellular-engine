package com.calmperson.cellular_field_fragment.simulation_context_panel

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.calmperson.cellular_field_fragment.simulation_context_panel.edit_page.EditSimulationPage
import com.calmperson.cellular_field_fragment.simulation_context_panel.info_page.SimulationInfoPage
import com.calmperson.cellular_field_fragment.simulation_context_panel.statistics_page.SimulationStatisticsPage

class SimulationContextPanelViewPagerAdapter(
    private val infoPage: SimulationInfoPage,
    private val editPage: EditSimulationPage,
    private val statisticsPage: SimulationStatisticsPage
) : RecyclerView.Adapter<SimulationContextPanelViewPagerAdapter.PanelVH>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PanelVH {
        val view = when (viewType) {
            0 -> infoPage
            1 -> editPage
            else -> statisticsPage
        }

        return PanelVH(view)
    }

    override fun getItemCount() = 3

    override fun getItemViewType(position: Int) = position

    override fun onBindViewHolder(holder: PanelVH, position: Int) {
    }

    class PanelVH(root: View) : RecyclerView.ViewHolder(root)
}