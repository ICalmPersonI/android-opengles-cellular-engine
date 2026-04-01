package com.calmperson.cellular_field_fragment.cellular_field_context_panel.cellular_field_navigation_pane

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.calmperson.cellular_field_fragment.databinding.CellularFieldContextPanelNavigationPaneItemBinding

class CellularFieldNavigationPaneRecyclerViewAdapter : androidx.recyclerview.widget.ListAdapter<
        CellularFieldNavigationPaneRecyclerViewItem,
        CellularFieldNavigationPaneRecyclerViewAdapter.VH
        >(diffUtil) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = CellularFieldContextPanelNavigationPaneItemBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding.root)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
    }

    companion object {
        val diffUtil =
            object : DiffUtil.ItemCallback<CellularFieldNavigationPaneRecyclerViewItem>() {
                override fun areItemsTheSame(
                    oldItem: CellularFieldNavigationPaneRecyclerViewItem,
                    newItem: CellularFieldNavigationPaneRecyclerViewItem
                ): Boolean = oldItem == newItem

                override fun areContentsTheSame(
                    oldItem: CellularFieldNavigationPaneRecyclerViewItem,
                    newItem: CellularFieldNavigationPaneRecyclerViewItem
                ): Boolean = oldItem == newItem
            }
    }


    class VH(view: View) : RecyclerView.ViewHolder(view)
}