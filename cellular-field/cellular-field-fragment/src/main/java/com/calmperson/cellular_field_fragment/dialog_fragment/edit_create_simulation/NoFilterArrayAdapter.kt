package com.calmperson.cellular_field_fragment.dialog_fragment.edit_create_simulation

import android.content.Context
import android.widget.ArrayAdapter
import android.widget.Filter


class NoFilterArrayAdapter<T>(
    context: Context,
    resource: Int,
    private val items: List<T?>
) : ArrayAdapter<T>(context, resource, items) {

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