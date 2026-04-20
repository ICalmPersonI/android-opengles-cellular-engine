package com.calmperson.cellular_field_fragment.reset_simulation_dialog_fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import com.calmperson.cellular_field_fragment.databinding.ResetSimulationDialogFragmentBinding
import com.calmperson.cellular_field_fragment.edit_create_simulation_dialog_fragment.NoFilterArrayAdapter
import com.calmperson.spatial_grid.api.InitialContent

class ResetSimulationDialogFragment : DialogFragment() {

    companion object {
        val TAG = ResetSimulationDialogFragment::class.simpleName
    }

    private val viewmodel: ResetSimulationDialogFragmentViewModel by viewModels()

    private var binding: ResetSimulationDialogFragmentBinding? = null

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = ResetSimulationDialogFragmentBinding.inflate(inflater, container, false)

        val items = InitialContent.entries.map(InitialContent::toString)
        val adapter = NoFilterArrayAdapter(
            requireContext(),
            com.calmperson.cellular_field_fragment.R.layout.drop_down_menu_item,
            items
        )
        binding?.ellularFieldContentTypeSelectorAutoCompleteTextView?.setAdapter(adapter)


        binding?.confirmButton?.setOnClickListener {

        }

        binding?.cancelButton?.setOnClickListener {
            dismiss()
        }

        return binding?.root
    }

}