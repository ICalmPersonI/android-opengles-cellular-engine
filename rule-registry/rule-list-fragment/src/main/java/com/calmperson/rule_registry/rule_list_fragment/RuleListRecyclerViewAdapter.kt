package com.calmperson.rule_registry.rule_list_fragment

import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.calmperson.resources.TwoLineListItem
import java.util.UUID

class RuleListRecyclerViewAdapter(
    private val onItemClick: (ruleId: UUID) -> Unit
) : ListAdapter<RuleListItem, RuleListRecyclerViewAdapter.VH>(diff) {

    class VH(
        private val view: TwoLineListItem
    ) : RecyclerView.ViewHolder(view) {

        fun bind(item: RuleListItem, onItemClick: (ruleId: UUID) -> Unit) = with(view) {
            setOnClickListener { onItemClick.invoke(item.id) }
            settwoLineListItem_title(item.name)
            setTwoLineListItem_content(item.id.toString())
        }

    }

    companion object {
        val diff = object : DiffUtil.ItemCallback<RuleListItem>() {

            override fun areItemsTheSame(oldItem: RuleListItem, newItem: RuleListItem): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: RuleListItem, newItem: RuleListItem): Boolean {
               return oldItem == newItem
            }

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = TwoLineListItem(parent.context).apply {
            layoutParams = ConstraintLayout.LayoutParams(
                ConstraintLayout.LayoutParams.MATCH_PARENT,
                ConstraintLayout.LayoutParams.WRAP_CONTENT
            )
        }
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = currentList[position]
        holder.bind(item, onItemClick)
    }
}