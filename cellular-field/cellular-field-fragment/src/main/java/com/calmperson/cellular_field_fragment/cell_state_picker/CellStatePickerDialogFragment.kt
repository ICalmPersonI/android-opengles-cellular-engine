package com.calmperson.cellular_field_fragment.cell_state_picker

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.calmperson.cellular_field_fragment.CellularFieldFragmentViewModel
import com.calmperson.cellular_field_fragment.R
import com.calmperson.cellular_field_fragment.databinding.CellStatePickerDialogFragmentBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CellStatePickerDialogFragment : DialogFragment() {

    private val viewModel: CellularFieldFragmentViewModel by viewModels(ownerProducer = { requireParentFragment() })

    private lateinit var binding: CellStatePickerDialogFragmentBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = CellStatePickerDialogFragmentBinding.inflate(inflater, container, false)
        val adapter = CellStatePickerRecyclerViewAdapter(
            onItemClick = { item ->
                viewModel.selectCellStateId(item.stateId)
                dismiss()
            }
        )
        viewModel.selectedSpatialGrid.value?.let { instance ->
            val list = instance.cellStateColorTable.getColors().mapIndexed { index, color ->
                CellStatePickerRecyclerViewItem(
                    stateId = index,
                    color = Color.valueOf(color.r, color.g, color.b, color.a).toArgb()
                )
            }
            adapter.submitList(list)
        }
        binding.recyclerView.adapter = adapter

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = binding.recyclerView
        recyclerView.post {
            val width = recyclerView.width
            val itemWidthPx = resources.getDimensionPixelSize(R.dimen.cell_state_picker_recycler_view_item_width)
            val spanCount = maxOf(1, width / itemWidthPx)
            binding.recyclerView.layoutManager = GridLayoutManager(requireContext(), spanCount)
        }
    }


}