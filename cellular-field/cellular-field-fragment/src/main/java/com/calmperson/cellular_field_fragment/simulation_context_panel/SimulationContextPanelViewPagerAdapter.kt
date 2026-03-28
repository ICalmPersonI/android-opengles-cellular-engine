package com.calmperson.cellular_field_fragment.simulation_context_panel

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelEditPageBinding
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelInfoPageBinding
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelStatisticsPageBinding
import com.calmperson.cellular_field_fragment.simulation_context_panel.edit_page.EditSimulationPageController
import com.calmperson.cellular_field_fragment.simulation_context_panel.info_page.SimulationInfoPageController
import com.calmperson.cellular_field_fragment.simulation_context_panel.statistics_page.SimulationStatisticsPageController

class SimulationContextPanelViewPagerAdapter(
    private val infoPageController: SimulationInfoPageController,
    private val editPageController: EditSimulationPageController,
    private val statisticsPageController: SimulationStatisticsPageController
) : RecyclerView.Adapter<SimulationContextPanelViewPagerAdapter.PanelVH>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PanelVH {
        val binding = when (viewType) {
            0 -> SimulationContextPanelInfoPageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            1 -> SimulationContextPanelEditPageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            else -> SimulationContextPanelStatisticsPageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        }
        when (viewType) {
            0 -> infoPageController.setup(
                binding = binding as SimulationContextPanelInfoPageBinding
            )
            1 -> editPageController.setup(
                binding = binding as SimulationContextPanelEditPageBinding
            )
            else -> statisticsPageController.setup(
                binding = binding as SimulationContextPanelStatisticsPageBinding
            )
        }

        return PanelVH(binding)
    }

    override fun getItemCount() = 3

    override fun getItemViewType(position: Int) = position

    override fun onBindViewHolder(holder: PanelVH, position: Int) {
    }

    class PanelVH(
        private val binding: ViewBinding
    ) : RecyclerView.ViewHolder(binding.root) {

    }
}