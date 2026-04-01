package com.calmperson.cellular_field_fragment.cell_state_picker

import android.view.ViewGroup
import android.widget.RelativeLayout
import androidx.recyclerview.widget.RecyclerView
import com.calmperson.cellular_field_fragment.R

class CellStatePickerRecyclerViewAdapter(
    private val items: List<CellStatePickerRecyclerViewItem>
) : RecyclerView.Adapter<CellStatePickerRecyclerViewAdapter.ViewHolder>() {

    private var onItemClick: (cellStateId: UByte) -> Unit = { }
    class ViewHolder(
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

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = CellStatePickerItem(parent.context).apply {
            layoutParams = RelativeLayout.LayoutParams(
                context.resources.getDimensionPixelSize(R.dimen.clickable_item_default_size),
                context.resources.getDimensionPixelSize(R.dimen.clickable_item_default_size)
            ).apply {
                radius = context.resources.getDimension(R.dimen.card_view_corner_radius)
            }
        }
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position], onItemClick)
    }

    override fun getItemCount(): Int = items.size

    fun setOnItemClickLister(click: (cellStateId: UByte) -> Unit) {
        this.onItemClick = click
    }
}