package com.calmperson.cellular_field_fragment.simulation_context_panel


import android.transition.TransitionManager
import android.view.View
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.repeatOnLifecycle
import com.calmperson.cellular_field_fragment.CellularFieldController
import com.calmperson.cellular_field_fragment.CellularFieldFragment
import com.calmperson.cellular_field_fragment.CellularFieldFragmentViewModel
import com.calmperson.cellular_field_fragment.R
import com.calmperson.cellular_field_fragment.ViewStateViewModel
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelBinding
import com.calmperson.cellular_field_fragment.simulation_context_panel.edit_page.EditSimulationPageController
import com.calmperson.cellular_field_fragment.simulation_context_panel.info_page.SimulationInfoPageController
import com.calmperson.cellular_field_fragment.simulation_context_panel.statistics_page.SimulationStatisticsPageController
import com.calmperson.toolbar_provider.ToolbarProvider
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class SimulationContextPanelController(
    private val fragment: CellularFieldFragment,
    private val binding: SimulationContextPanelBinding,
    private val cellularFieldController: CellularFieldController,
    private val fragmentViewModel: CellularFieldFragmentViewModel,
    private val viewStateViewModel: ViewStateViewModel,
) {

    val editPageController = EditSimulationPageController()
    val statisticsPageController = SimulationStatisticsPageController(
        fragmentViewModel = fragmentViewModel,
        cellularFieldController = cellularFieldController
    )
    val infoPageController = SimulationInfoPageController()

    init {
        val adapter = SimulationContextPanelViewPagerAdapter(
            infoPageController = infoPageController,
            editPageController = editPageController,
            statisticsPageController = statisticsPageController
        )
        binding.viewPager.adapter = adapter
        binding.viewPager.offscreenPageLimit = adapter.itemCount

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            when (position) {
                0 -> {
                    tab.setIcon(R.drawable.info)
                    tab.text = "Information"
                }

                1 -> {
                    tab.setIcon(R.drawable.pencil_edit)
                    tab.text = "Edit"
                }

                2 -> {
                    tab.setIcon(R.drawable.chart)
                    tab.text = "Statistics"
                }
            }
        }.attach()

        binding.showHideViewPagerButton.setOnClickListener {
            if (viewStateViewModel.isSimulationContextPanelViewPagerOpen.value) {
                viewStateViewModel.closeSimulationContextPanelViewPager()
            } else {
                viewStateViewModel.openSimulationContextPanelViewPager()
            }
        }

        observeSelectedSimulation()
        observeIsSimulationContextPanelViewPagerOpen()
    }

    private fun observeSelectedSimulation() = with(fragment) {
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                fragmentViewModel.selectedSimulation.onEach { simulation ->
                    val toolbar = (requireActivity() as ToolbarProvider).getToolbar()
                    if (simulation == null) {
                        toolbar.title = "Click on simulation"
                        closeSimulationContextPanel()

                        viewStateViewModel.closeSimulationContextPanelViewPager()
                    } else {
                        toolbar.title = simulation.toString()
                        openSimulationContextPanel()
                    }
                }.launchIn(this)
            }
        }
    }

    private fun observeIsSimulationContextPanelViewPagerOpen() = with(fragment) {
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewStateViewModel.isSimulationContextPanelViewPagerOpen.onEach { isOpen ->
                    if (isOpen) {
                        openViewPager()
                        binding.showHideViewPagerButton.icon = ResourcesCompat.getDrawable(resources, R.drawable.caret_up, null)
                    } else {
                        closeViewPager()
                        binding.showHideViewPagerButton.icon = ResourcesCompat.getDrawable(resources, R.drawable.caret_down, null)
                    }
                }.launchIn(this)
            }
        }
    }

    private fun openViewPager() {
        val root = binding.root
        val viewpager = binding.viewPager
        TransitionManager.endTransitions(root)

        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(viewpager.id, View.VISIBLE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)

        root.post {
            viewpager.visibility = View.VISIBLE
            viewpager.setCurrentItem(viewpager.currentItem, false)
        }
    }

    private fun closeViewPager() {
        val root = binding.root
        val viewpager = binding.viewPager
        TransitionManager.endTransitions(root)

        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(viewpager.id, View.GONE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)

        root.post {
            viewpager.visibility = View.GONE
        }
    }

    private fun openSimulationContextPanel() {
        val root = binding.root
        val tabLayout = binding.tabLayout
        val showHideViewPagerButton = binding.showHideViewPagerButton
        TransitionManager.endTransitions(root)

        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(tabLayout.id, View.VISIBLE)
        constraintSet.setVisibility(showHideViewPagerButton.id, View.VISIBLE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)

        root.post {
            tabLayout.visibility = View.VISIBLE
            showHideViewPagerButton.visibility = View.VISIBLE
        }
    }

    private fun closeSimulationContextPanel() {
        val root = binding.root
        val tabLayout = binding.tabLayout
        val showHideViewPagerButton = binding.showHideViewPagerButton
        TransitionManager.endTransitions(root)

        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(tabLayout.id, View.GONE)
        constraintSet.setVisibility(showHideViewPagerButton.id, View.GONE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)

        root.post {
            tabLayout.visibility = View.GONE
            showHideViewPagerButton.visibility = View.GONE
        }
    }

}