package com.calmperson.cellularfieldfragment.createnewwindowdialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import com.calmperson.cellularfieldfragment.CellularFieldFragmentViewModel
import com.calmperson.cellularfieldfragment.databinding.CreateNewWindowDialogFragmentBinding

class CreateNewWindowDialogFragment : DialogFragment() {

    companion object {
        val TAG = CreateNewWindowDialogFragment::class.simpleName

        private const val TOUCH_X = "touch_x"
        private const val TOUCH_Y = "touch_y"
        fun newInstance(x: Int, y: Int): CreateNewWindowDialogFragment {
            val fragment = CreateNewWindowDialogFragment()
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
            viewmodel.createWindow(x, y, width, height)
            dismiss()
        }
        return binding.root
    }

}