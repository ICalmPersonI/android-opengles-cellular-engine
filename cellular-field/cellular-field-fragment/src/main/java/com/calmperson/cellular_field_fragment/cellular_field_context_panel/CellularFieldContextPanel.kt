package com.calmperson.cellular_field_fragment.cellular_field_context_panel

import android.content.Context
import android.graphics.Color
import android.transition.TransitionManager
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.calmperson.cellular_field_fragment.databinding.CellularFieldContextPanelBinding
import com.google.android.material.transition.platform.MaterialArcMotion
import com.google.android.material.transition.platform.MaterialContainerTransform
import com.calmperson.cellular_field_fragment.R
import com.calmperson.cellular_field_fragment.cellular_field_context_panel.cellular_field_simulation_list_page.SimulationListPage
import com.calmperson.cellular_field_fragment.cellular_field_context_panel.cellular_frequency_settings_page.CellularFieldSettingsPage
import com.google.android.material.tabs.TabLayoutMediator

class CellularFieldContextPanel @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {

    private val binding = CellularFieldContextPanelBinding.inflate(LayoutInflater.from(context), this)

    val simulationListPage = SimulationListPage(context)
    val settingsPage = CellularFieldSettingsPage(context)

    init {
        val viewPagerAdapter = CellularFieldContextPanelViewPagerAdapter(
            settingsPage = settingsPage,
            simulationListPage = simulationListPage
        )
        binding.viewPager.adapter = viewPagerAdapter
        binding.viewPager.offscreenPageLimit = viewPagerAdapter.itemCount

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            when (position) {
                0 -> {
                    tab.setIcon(R.drawable.settings)
                    tab.text = "Settings"
                }

                1 -> {
                    tab.setIcon(R.drawable.compass)
                    tab.text = "Simulation list"
                }
            }
        }.attach()

        collapsePanel()

        binding.revealPanelFab.setOnClickListener {
            binding.scrim.visibility = VISIBLE
            revealPanel()
        }

        binding.scrim.setOnClickListener {
            binding.scrim.visibility = GONE
            collapsePanel()
        }

    }

    private fun revealPanel() {
        val transform = MaterialContainerTransform().apply {
            startView = binding.revealPanelFab
            endView = binding.content

            addTarget(endView)

            duration = 600L
            pathMotion = MaterialArcMotion()

            scrimColor = Color.TRANSPARENT
            transitionDirection = MaterialContainerTransform.TRANSITION_DIRECTION_ENTER
            fitMode = MaterialContainerTransform.FIT_MODE_HEIGHT
            fadeMode = MaterialContainerTransform.FADE_MODE_IN
            //fadeProgressThresholds = MaterialContainerTransform.ProgressThresholds(0.0f, 1f)
        }

        TransitionManager.beginDelayedTransition(this, transform)
        binding.revealPanelFab.visibility = GONE
        binding.content.visibility = VISIBLE
    }

    private fun collapsePanel() {
        val transform = MaterialContainerTransform().apply {
            startView =  binding.content
            endView = binding.revealPanelFab

            addTarget(endView)

            duration = 600L
            pathMotion = MaterialArcMotion()

            scrimColor = Color.TRANSPARENT
            transitionDirection = MaterialContainerTransform.TRANSITION_DIRECTION_RETURN
            fitMode = MaterialContainerTransform.FIT_MODE_HEIGHT
            fadeMode = MaterialContainerTransform.FADE_MODE_OUT
            //fadeProgressThresholds = MaterialContainerTransform.ProgressThresholds(0.0f, 1f)
        }

        TransitionManager.beginDelayedTransition(this, transform)
        binding.revealPanelFab.visibility = VISIBLE
        binding.content.visibility = GONE
    }

}