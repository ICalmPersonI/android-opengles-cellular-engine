package com.calmperson.rule_registry.rule_list_fragment

import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.calmperson.resources.TwoLineListItem
import com.calmperson.resources.R
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class RuleListRecyclerViewAdapter @OptIn(ExperimentalUuidApi::class) constructor(
    private val onItemClick: (ruleId: Uuid) -> Unit
) : ListAdapter<RuleListItem, RuleListRecyclerViewAdapter.ViewHolder>(diff) {

    class ViewHolder(
        private val view: TwoLineListItem
    ) : RecyclerView.ViewHolder(view) {

        @OptIn(ExperimentalUuidApi::class)
        fun bind(item: RuleListItem, onItemClick: (ruleId: Uuid) -> Unit) = with(view) {
            setOnClickListener { onItemClick.invoke(item.id) }
            settwoLineListItem_title(item.name)
            setTwoLineListItem_content(
                view.context.resources.getString(
                    if (item.isValid) R.string.status_valid else R.string.status_invalid
                )
            )
        }

    }

    companion object {
        @OptIn(ExperimentalUuidApi::class)
        val diff = object : DiffUtil.ItemCallback<RuleListItem>() {

            override fun areItemsTheSame(oldItem: RuleListItem, newItem: RuleListItem): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: RuleListItem, newItem: RuleListItem): Boolean {
               return oldItem == newItem
            }

        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = TwoLineListItem(parent.context).apply {
            layoutParams = ConstraintLayout.LayoutParams(
                ConstraintLayout.LayoutParams.MATCH_PARENT,
                ConstraintLayout.LayoutParams.WRAP_CONTENT
            )
        }
        return ViewHolder(binding)
    }

    @OptIn(ExperimentalUuidApi::class)
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = currentList[position]
        holder.bind(item, onItemClick)
    }
}