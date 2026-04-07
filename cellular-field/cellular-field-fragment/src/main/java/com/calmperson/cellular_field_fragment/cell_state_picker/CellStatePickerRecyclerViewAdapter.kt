package com.calmperson.cellular_field_fragment.cell_state_picker

import android.view.ViewGroup
import android.widget.RelativeLayout
import androidx.recyclerview.widget.RecyclerView

class CellStatePickerRecyclerViewAdapter(
    private val items: List<CellStatePickerRecyclerViewItem>
) : RecyclerView.Adapter<CellStatePickerRecyclerViewAdapter.VH>() {

    private var onItemClick: (cellStateId: UByte) -> Unit = { }
    class VH(
        private val view: CellStatePickerItem,
    ) : RecyclerView.ViewHolder(view) {

        fun bind(item: CellStatePickerRecyclerViewItem, onItemClick: (cellStateId: UByte) -> Unit) {
            view.setValue(item.stateId.toInt())
            view.setColor(item.color)
            view.setOnClickListener {
                onItemClick(item.stateId)
            }
        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = CellStatePickerItem(parent.context).apply {
            layoutParams = RelativeLayout.LayoutParams(
                context.resources.getDimensionPixelSize(com.calmperson.resources.R.dimen.clickable_item_default_size),
                context.resources.getDimensionPixelSize(com.calmperson.resources.R.dimen.clickable_item_default_size)
            )
            radius = 0f
        }
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position], onItemClick)
    }

    override fun getItemCount(): Int = items.size

    fun setOnItemClickLister(click: (cellStateId: UByte) -> Unit) {
        this.onItemClick = click
    }
}