package com.calmperson.cellular_field_fragment.draw_mode_panel.cell_state_struct

import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import kotlin.uuid.ExperimentalUuidApi

class CellStateStructRecyclerViewAdapter(
    private val onValueChangeListener: (value: Int, position: Int) -> Unit
) : ListAdapter<CellStateStructItemState, CellStateStructRecyclerViewAdapter.VH>(diffUtil) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        return VH(
            CellStateStructItem(parent.context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
        )
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val state = currentList[position]
        holder.bind(state, position, itemCount)
    }

    override fun onBindViewHolder(holder: VH, position: Int, payloads: MutableList<Any>) {
        if (payloads.isNotEmpty()) {
            val state = currentList[position]
            payloads.forEach {
                when (it) {
                    is Payload.ValueChanged -> holder.update(state.value)
                }
            }
        } else {
            super.onBindViewHolder(holder, position, payloads)
        }
    }

    private sealed interface Payload {
        object ValueChanged : Payload
    }

    companion object {
        @OptIn(ExperimentalUuidApi::class)
        val diffUtil = object : DiffUtil.ItemCallback<CellStateStructItemState>() {

            override fun areItemsTheSame(
                oldItem: CellStateStructItemState,
                newItem: CellStateStructItemState
            ): Boolean = oldItem.id == newItem.id

            override fun areContentsTheSame(
                oldItem: CellStateStructItemState,
                newItem: CellStateStructItemState
            ): Boolean = oldItem == newItem

            override fun getChangePayload(
                oldItem: CellStateStructItemState,
                newItem: CellStateStructItemState
            ): Payload? = when {
                oldItem.value != newItem.value-> Payload.ValueChanged
                else -> null
            }

        }
    }

    inner class VH(private val item: CellStateStructItem) : RecyclerView.ViewHolder(item) {

        fun bind(state: CellStateStructItemState, position: Int, itemCount: Int) {
            item.setName(state.name)
            item.setRange(state.range)
            item.setValue(state.value)
            item.updateAppearance(position, itemCount)

            item.setOnValueChangeListener { _, value, _ ->
                onValueChangeListener.invoke(value.toInt(), position)
            }
        }

        fun update(value: Int) {
            item.setValue(value)
        }

    }

}