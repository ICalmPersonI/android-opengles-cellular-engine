package com.calmperson.cellularfieldfragment

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import com.calmperson.api.core.simulation.Simulation
import com.calmperson.cellularfieldfragment.databinding.SimulationControlDialogFragmentBinding


public class SimulationControlDialogFragment : DialogFragment() {

    public companion object {
        private val TAG = SimulationControlDialogFragment::class.simpleName

        private const val TOUCH_X = "touch_x"
        private const val TOUCH_Y = "touch_y"

        public fun newInstance(x: Int, y: Int): SimulationControlDialogFragment {
            val fragment = SimulationControlDialogFragment()
            val args = Bundle()
            args.putInt(TOUCH_X, x)
            args.putInt(TOUCH_Y, y)
            fragment.arguments = args
            return fragment
        }
    }

    private val viewModel: CellularFieldFragmentViewModel by viewModels(ownerProducer = { requireParentFragment() })
    private lateinit var binding: SimulationControlDialogFragmentBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        setupBinding(inflater, container)

        val args = requireArguments()
        val x = args.getInt(TOUCH_X)
        val y = args.getInt(TOUCH_Y)

        val bounds = viewModel.simulationBoundsManager.get(x, y)
        if (bounds == null) return binding.root

        val simulation: Simulation? = viewModel.simulationManager.get(bounds.simulationId)
        if (simulation == null) {
            dismiss()
            return binding.root
        }

        binding.simulationNameTextView.text = simulation.toString()

        binding.playButton.setOnClickListener {
            simulation.start()
        }
        binding.pauseButton.setOnClickListener {
            simulation.stop()
        }

        return binding.root
    }

    private fun setupBinding(inflater: LayoutInflater, container: ViewGroup?) {
        binding = SimulationControlDialogFragmentBinding.inflate(inflater, container, false)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.setCanceledOnTouchOutside(true)
        return dialog
    }

}