package com.calmperson.cellular_field_fragment.rule_list

import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.calmperson.resources.TwoLineListItem
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class RuleListRecyclerViewAdapter (
    private val onItemClickListener: (ruleId: Uuid) -> Unit
) : ListAdapter<RuleListItem, RuleListRecyclerViewAdapter.VH>(diffUtil) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = TwoLineListItem(parent.context).apply {
            layoutParams =
                ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = currentList[position]
        holder.bind(item)
        holder.view.setOnClickListener {
            onItemClickListener.invoke(item.ruleId)
        }
    }

    companion object {
        val diffUtil = object : DiffUtil.ItemCallback<RuleListItem>() {
                override fun areItemsTheSame(
                    oldItem: RuleListItem,
                    newItem: RuleListItem
                ): Boolean = oldItem.ruleId == newItem.ruleId

                override fun areContentsTheSame(
                    oldItem: RuleListItem,
                    newItem: RuleListItem
                ): Boolean = oldItem == newItem
            }
    }

    class VH(
        val view: TwoLineListItem
    ) : RecyclerView.ViewHolder(view) {

        fun bind(item: RuleListItem) {
            view.setTwoLineListItem_title(item.ruleName)
            view.setTwoLineListItem_content(item.ruleId.toString())
        }

    }
}