package com.calmperson.cellular_field_fragment.dialog_fragment.reset_simulation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult
import com.calmperson.cellular_field_fragment.R
import com.calmperson.cellular_field_fragment.databinding.ResetSimulationDialogFragmentBinding
import com.calmperson.cellular_field_fragment.dialog_fragment.edit_create_simulation.NoFilterArrayAdapter
import com.calmperson.spatial_grid.api.SpatialGridContent

class ResetSimulationDialogFragment : DialogFragment() {

    object Args {
        const val SIMULATION_ID = "simulation_id"
        const val SPATIAL_GRID_CONTENT = "spatial_grid_content"
    }

    companion object {
        val TAG = ResetSimulationDialogFragment::class.simpleName!!
    }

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

        val items = SpatialGridContent.entries.map(SpatialGridContent::toString)
        val adapter = NoFilterArrayAdapter(
            requireContext(),
            R.layout.drop_down_menu_item,
            items
        )
        binding?.ellularFieldContentTypeSelectorAutoCompleteTextView?.setAdapter(adapter)


        binding?.confirmButton?.setOnClickListener {
            val args = requireArguments()
            val bundle = Bundle().apply {
                binding?.ellularFieldContentTypeSelectorAutoCompleteTextView?.text?.let {
                    putString(Args.SPATIAL_GRID_CONTENT, it.toString())
                    putLong(Args.SIMULATION_ID, args.getLong(Args.SIMULATION_ID))
                }
            }
            setFragmentResult(TAG, bundle)

            dismiss()
        }

        binding?.cancelButton?.setOnClickListener {
            dismiss()
        }

        return binding?.root
    }

}