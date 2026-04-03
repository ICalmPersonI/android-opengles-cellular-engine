package com.calmperson.cellular_field_fragment.cellular_field_context_panel.cellular_field_simulation_list_page

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.calmperson.cellular_field_fragment.databinding.CellularFieldContextPanelSimulationListPageItemBinding

class SimulationListPageRecyclerViewAdapter(
) : androidx.recyclerview.widget.ListAdapter<SimulationListPageRecyclerViewItem, SimulationListPageRecyclerViewAdapter.VH>(diffUtil) {


    private var onItemClickListener: ((simulationId: Long) -> Unit)? = null


    fun setOnItemClickListener(listener: (simulationId: Long) -> Unit) {
        this.onItemClickListener = listener
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = CellularFieldContextPanelSimulationListPageItemBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = currentList[position]
        holder.bind(item)
        holder.binding.root.setOnClickListener {
            onItemClickListener?.invoke(item.simulationId)
        }
    }

    companion object {
        val diffUtil =
            object : DiffUtil.ItemCallback<SimulationListPageRecyclerViewItem>() {
                override fun areItemsTheSame(
                    oldItem: SimulationListPageRecyclerViewItem,
                    newItem: SimulationListPageRecyclerViewItem
                ): Boolean = oldItem == newItem

                override fun areContentsTheSame(
                    oldItem: SimulationListPageRecyclerViewItem,
                    newItem: SimulationListPageRecyclerViewItem
                ): Boolean = oldItem == newItem
            }
    }


    class VH(
        val binding: CellularFieldContextPanelSimulationListPageItemBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: SimulationListPageRecyclerViewItem) {
            binding.title = item.title
            binding.content = item.content
        }

    }
}