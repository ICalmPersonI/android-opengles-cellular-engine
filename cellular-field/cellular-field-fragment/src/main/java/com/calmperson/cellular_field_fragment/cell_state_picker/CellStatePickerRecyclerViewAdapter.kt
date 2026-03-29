package com.calmperson.cellular_field_fragment.cell_state_picker

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.calmperson.cellular_field_fragment.databinding.CellStatePickerItemBinding

class CellStatePickerRecyclerViewAdapter(
    private val items: List<CellStatePickerRecyclerViewItem>
) : RecyclerView.Adapter<CellStatePickerRecyclerViewAdapter.ViewHolder>() {

    private var onItemClick: (cellStateId: UByte) -> Unit = { }
    class ViewHolder(
        private val binding: CellStatePickerItemBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: CellStatePickerRecyclerViewItem, onItemClick: (cellStateId: UByte) -> Unit) {
            binding.cellStateIdTextView.text = item.stateId.toString()
            binding.root.setCardBackgroundColor(item.color)
            binding.root.setOnClickListener {
                onItemClick(item.stateId)
            }
        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = CellStatePickerItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position], onItemClick)
    }

    override fun getItemCount(): Int = items.size

    fun setOnItemClickLister(click: (cellStateId: UByte) -> Unit) {
        this.onItemClick = click
    }
}