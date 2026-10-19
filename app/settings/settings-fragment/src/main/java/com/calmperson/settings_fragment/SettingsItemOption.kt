package com.calmperson.settings_fragment

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import com.calmperson.settings_fragment.databinding.SettingsItemOptionBinding
import com.google.android.material.listitem.ListItemLayout

class SettingsItemOption @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ListItemLayout(context, attrs) {

    private val binding = SettingsItemOptionBinding.inflate(LayoutInflater.from(context), this)

    fun setLabel(string: String) {
        binding.label.text = string
    }

    fun isChecked(checked: Boolean) {
        binding.cardView.isChecked = checked
    }

    fun setOnClickListener(listener: (View) -> Unit) {
        binding.cardView.setOnClickListener(listener)
    }

}