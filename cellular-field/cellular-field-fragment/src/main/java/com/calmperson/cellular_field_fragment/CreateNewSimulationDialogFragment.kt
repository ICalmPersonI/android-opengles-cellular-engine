package com.calmperson.cellular_field_fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import com.calmperson.cellular_field_fragment.databinding.CreateNewWindowDialogFragmentBinding

class CreateNewSimulationDialogFragment : DialogFragment() {

    companion object {
        private val TAG = CreateNewSimulationDialogFragment::class.simpleName

        private const val TOUCH_X = "touch_x"
        private const val TOUCH_Y = "touch_y"

        fun newInstance(x: Int, y: Int): CreateNewSimulationDialogFragment {
            val fragment = CreateNewSimulationDialogFragment()
            val args = Bundle()
            args.putInt(TOUCH_X, x)
            args.putInt(TOUCH_Y, y)
            fragment.arguments = args
            return fragment
        }
    }

    private val viewmodel: CellularFieldFragmentViewModel by viewModels(ownerProducer = { requireParentFragment() })
    private lateinit var binding: CreateNewWindowDialogFragmentBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val args = requireArguments()
        val x = args.getInt(TOUCH_X)
        val y = args.getInt(TOUCH_Y)

        binding = CreateNewWindowDialogFragmentBinding.inflate(inflater, container, false)
        binding.cancelButton.setOnClickListener {
            dismiss()
        }
        binding.confirmButton.setOnClickListener {
            val width = binding.widthValue.text.toString().toInt()
            val height = binding.heightValue.text.toString().toInt()
            //viewmodel.createSimulation(x, y, width, height)
            dismiss()
        }
        return binding.root
    }

}