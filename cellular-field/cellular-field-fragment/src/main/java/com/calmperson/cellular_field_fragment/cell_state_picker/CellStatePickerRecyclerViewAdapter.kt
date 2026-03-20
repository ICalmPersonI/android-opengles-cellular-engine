package com.calmperson.cellular_field_fragment.cell_state_picker

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.calmperson.cellular_field_fragment.databinding.CellStatePickerDialogFragmentItemBinding

class CellStatePickerRecyclerViewAdapter(
    private val onItemClick: (CellStatePickerRecyclerViewItem) -> Unit
) : ListAdapter<CellStatePickerRecyclerViewItem, CellStatePickerRecyclerViewAdapter.ViewHolder>(DiffCallback()) {

    class ViewHolder(
        private val binding: CellStatePickerDialogFragmentItemBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CellStatePickerRecyclerViewItem, onItemClick: (CellStatePickerRecyclerViewItem) -> Unit) {
            binding.cellStateIdTextView.text = item.stateId.toString()
            binding.root.setCardBackgroundColor(item.color)
            binding.root.setOnClickListener {
                onItemClick(item)
            }
        }

    }

    class DiffCallback : DiffUtil.ItemCallback<CellStatePickerRecyclerViewItem>() {

        override fun areItemsTheSame(
            oldItem: CellStatePickerRecyclerViewItem,
            newItem: CellStatePickerRecyclerViewItem
        ): Boolean = oldItem.stateId == newItem.stateId

        override fun areContentsTheSame(
            oldItem: CellStatePickerRecyclerViewItem,
            newItem: CellStatePickerRecyclerViewItem
        ): Boolean = oldItem == newItem

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = CellStatePickerDialogFragmentItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = currentList[position]
        holder.bind(item, onItemClick)
    }
}