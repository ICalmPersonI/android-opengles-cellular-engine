package com.calmperson.cellular_field_fragment.dialog_fragment.simulation_list

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.calmperson.cellular_field_fragment.databinding.SimulationListSideSheetDialogFragmentBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import androidx.core.graphics.drawable.toDrawable
import com.calmperson.cellular_field_fragment.CellularFieldFragmentViewModel

@AndroidEntryPoint
class SimulationListSideSheetDialog : DialogFragment() {

    companion object {
        val TAG = SimulationListSideSheetDialog::class.simpleName!!
    }

    private val viewmodel: SimulationListSideSheetDialogViewModel by viewModels()
    private val parentViewmodel: CellularFieldFragmentViewModel by viewModels(ownerProducer = { requireParentFragment() })

    private var _binding: SimulationListSideSheetDialogFragmentBinding? = null
    private val binding: SimulationListSideSheetDialogFragmentBinding
        get() = _binding ?: throw IllegalStateException()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = SimulationListSideSheetDialogFragmentBinding.inflate(inflater, container, false)

        setStyle(STYLE_NO_FRAME, android.R.style.Theme_Black_NoTitleBar_Fullscreen)

        binding.closeDialogButton.setOnClickListener {
            dismiss()
        }

        val adapter = SimulationListSideSheetDialogRecyclerViewAdapter()
        binding.recyclerView.adapter = adapter

        adapter.setOnItemClickListener { id ->
            parentViewmodel.selectSimulation(id)
            dismiss()
        }

        viewmodel.simulationsList
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach(adapter::submitList)
            .launchIn(viewLifecycleOwner.lifecycleScope)

        return binding.root
    }


    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setLayout(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setGravity(Gravity.END)
            setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

}