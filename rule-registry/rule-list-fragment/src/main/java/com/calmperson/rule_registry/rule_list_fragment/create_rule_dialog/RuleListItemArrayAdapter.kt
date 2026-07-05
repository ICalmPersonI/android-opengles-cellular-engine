package com.calmperson.rule_registry.rule_list_fragment.create_rule_dialog

import android.content.Context
import android.widget.ArrayAdapter
import android.widget.Filter
import com.calmperson.rule_registry.rule_list_fragment.RuleListItem

class RuleListItemArrayAdapter(
    context: Context,
    resource: Int,
    private val items: List<RuleListItem>
) : ArrayAdapter<RuleListItem>(context, resource, items) {

    override fun getFilter(): Filter = object : Filter() {
        protected override fun performFiltering(constraint: CharSequence?): FilterResults {
            val results = FilterResults()
            results.values = items
            results.count = items.size
            return results
        }

        protected override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
            notifyDataSetChanged()
        }
    }

}