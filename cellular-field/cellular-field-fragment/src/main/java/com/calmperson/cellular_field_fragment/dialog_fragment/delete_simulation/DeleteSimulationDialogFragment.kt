package com.calmperson.cellular_field_fragment.dialog_fragment.delete_simulation

import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import com.calmperson.cellular_field_fragment.databinding.DeleteSimulationDialogFragmentBinding
import com.calmperson.resources.R
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DeleteSimulationDialogFragment : DialogFragment() {

    object Args {
        const val SIMULATION_ID = "simulation_id"
        const val SIMULATION_NAME = "simulation_name"
    }

    companion object {
        val TAG = DeleteSimulationDialogFragment::class.simpleName!!
    }

    private val viewModel: DeleteSimulationDialogFragmentViewModel by viewModels()

    private var binding: DeleteSimulationDialogFragmentBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DeleteSimulationDialogFragmentBinding.inflate(inflater, container, false)

        val args = requireArguments()
        val id = args.getLong(Args.SIMULATION_ID)
        val name = args.getString(Args.SIMULATION_NAME).toString()

        val text = resources.getString(R.string.delete_simulation_message, name)
        val builder = SpannableStringBuilder(text)
        val start = text.indexOf(name)
        val end = start + name.length

        builder.setSpan(
            StyleSpan(Typeface.BOLD),
            start, end,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        binding?.messageTextView?.text = builder

        binding?.confirmButton?.setOnClickListener {
            viewModel.deleteSimulation(id)
            dismiss()
        }

        binding?.cancelButton?.setOnClickListener {
            dismiss()
        }

        return binding?.root
    }

}