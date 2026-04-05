package com.calmperson.cellular_field_fragment.cellular_field_context_panel.simulation_list_page

import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.calmperson.cellular_field_fragment.list.TwoLineListItem

class SimulationListPageRecyclerViewAdapter(
) : androidx.recyclerview.widget.ListAdapter<SimulationListPageRecyclerViewItem, SimulationListPageRecyclerViewAdapter.VH>(diffUtil) {


    private var onItemClickListener: ((simulationId: Long) -> Unit)? = null


    fun setOnItemClickListener(listener: (simulationId: Long) -> Unit) {
        this.onItemClickListener = listener
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        return VH(TwoLineListItem(parent.context))
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = currentList[position]
        holder.bind(item)
        holder.view.setOnClickListener {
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
        val view: TwoLineListItem
    ) : RecyclerView.ViewHolder(view) {

        fun bind(item: SimulationListPageRecyclerViewItem) {
            view.settwoLineListItem_title(item.title)
            view.setTwoLineListItem_content(item.content)
        }

    }
}