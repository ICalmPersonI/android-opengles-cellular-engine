package com.calmperson.cellular_field_fragment.cellular_field_context_panel.simulation_list_page

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.findViewTreeViewModelStoreOwner
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.calmperson.cellular_field_fragment.databinding.CellularFieldContextPanelSimulationListPageBinding
import com.calmperson.resources.R
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class SimulationListPage @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    private val binding = CellularFieldContextPanelSimulationListPageBinding.inflate(LayoutInflater.from(context), this, true)

    private val adapter = SimulationListPageRecyclerViewAdapter()

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)

        binding.recyclerView.apply {
            val top = context.resources.getDimensionPixelSize(R.dimen.spacing_section)
            val start = context.resources.getDimensionPixelSize(R.dimen.spacing_screen_horizontal)
            val end = context.resources.getDimensionPixelSize(R.dimen.spacing_screen_horizontal)
            val bottom = context.resources.getDimensionPixelSize(R.dimen.spacing_section)
            setPadding(start, top, end, bottom)
            clipToPadding = false
        }

        val layoutManager = LinearLayoutManager(context).apply { orientation = GridLayoutManager.VERTICAL }
        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = layoutManager
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()

        val lifecycleOwner = findViewTreeLifecycleOwner() ?: throw IllegalStateException()
        val viewModelStoreOwner = findViewTreeViewModelStoreOwner() ?: throw IllegalStateException()
        val viewModel = ViewModelProvider(viewModelStoreOwner)[SimulationListPageViewModel::class.java]

        viewModel.simulationsList
            .flowWithLifecycle(lifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach(adapter::submitList)
            .launchIn(lifecycleOwner.lifecycleScope)
    }

    fun setOnItemClickListener(listener: (simulationId: Long) -> Unit) {
        adapter.setOnItemClickListener(listener)
    }

}