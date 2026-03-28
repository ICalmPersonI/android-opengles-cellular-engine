package com.calmperson.cellular_field_fragment.create_simulation_dialog_framgnet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import com.calmperson.cellular_field_fragment.CellularFieldFragmentViewModel
import com.calmperson.cellular_field_fragment.databinding.CreateSimulationDialogFramgnetBinding

class CreateSimulationDialogFragment : DialogFragment() {

    private val viewmodel: CellularFieldFragmentViewModel by viewModels(ownerProducer = { requireParentFragment() })
    private lateinit var binding: CreateSimulationDialogFramgnetBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = CreateSimulationDialogFramgnetBinding.inflate(inflater, container, false)

        binding.confirmButton.setOnClickListener {

        }
        binding.cancelButton.setOnClickListener {
            dismiss()
        }

        return binding.root
    }
}