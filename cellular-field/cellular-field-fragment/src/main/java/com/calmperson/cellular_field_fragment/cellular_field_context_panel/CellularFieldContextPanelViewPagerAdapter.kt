package com.calmperson.cellular_field_fragment.cellular_field_context_panel

import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.calmperson.cellular_field_fragment.cellular_field_context_panel.cellular_field_simulation_list_page.SimulationListPage
import com.calmperson.cellular_field_fragment.cellular_field_context_panel.cellular_frequency_settings_page.CellularFieldSettingsPage

class CellularFieldContextPanelViewPagerAdapter(
    private val settingsPage: CellularFieldSettingsPage,
    private val simulationListPage: SimulationListPage,
) : RecyclerView.Adapter<CellularFieldContextPanelViewPagerAdapter.PageVH>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageVH {
        val view = when (viewType) {
            0 -> settingsPage
            else -> simulationListPage
        }

        return PageVH(view)
    }

    override fun getItemCount() = 2

    override fun getItemViewType(position: Int) = position

    override fun onBindViewHolder(holder: PageVH, position: Int) {
    }

    class PageVH(root: View) : RecyclerView.ViewHolder(root)
}