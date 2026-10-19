package com.calmperson.rule_registry.rule_view_fragment.impl.panel.suggestion

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.SuggestionPanelItemBinding

class SuggestionPanelRecyclerViewAdapter(
    var onItemClickListener: (String) -> Unit
) : ListAdapter<String, SuggestionPanelRecyclerViewAdapter.VH>(diffCallback()) {

    companion object {
        fun diffCallback() = object : DiffUtil.ItemCallback<String>() {
            override fun areItemsTheSame(
                oldItem: String,
                newItem: String
            ): Boolean = oldItem == newItem

            override fun areContentsTheSame(
                oldItem: String,
                newItem: String
            ): Boolean = oldItem == newItem
        }
    }

    inner class VH(
        private val binding: SuggestionPanelItemBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(token: String) {
            binding.content.text = token
            binding.content.setOnClickListener {
                onItemClickListener.invoke(token)
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): VH {
        val binding = SuggestionPanelItemBinding.inflate(LayoutInflater.from(parent.context))
        return VH(binding)
    }

    override fun onBindViewHolder(
        holder: VH,
        position: Int
    ) {
        val item = currentList[position]
        holder.bind(item)
    }

}