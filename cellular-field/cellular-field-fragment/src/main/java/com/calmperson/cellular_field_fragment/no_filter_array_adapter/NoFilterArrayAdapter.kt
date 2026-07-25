package com.calmperson.cellular_field_fragment.no_filter_array_adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Filter
import android.widget.TextView
import com.calmperson.resources.R

class NoFilterArrayAdapter(
    private val context: Context,
    private val resource: Int,
    private val items: List<NoFilterArrayAdapterItem>
) : ArrayAdapter<NoFilterArrayAdapterItem>(context, resource, items) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        return createViewFromResource(position, convertView, parent)
    }

    override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
        return createViewFromResource(position, convertView, parent)
    }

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

    private fun createViewFromResource(position: Int, convertView: View?, parent: ViewGroup): View {
        var view = convertView
        if (view == null) {
            view = LayoutInflater.from(context).inflate(resource, parent, false)
        }

        val textView = view.findViewById<TextView>(R.id.text_view)
        getItem(position)?.let { item -> textView.text = item.text.asString(context) }

        return view
    }
}