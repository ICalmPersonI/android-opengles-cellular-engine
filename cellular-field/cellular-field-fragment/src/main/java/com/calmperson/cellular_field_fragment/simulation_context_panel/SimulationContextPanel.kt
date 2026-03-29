package com.calmperson.cellular_field_fragment.simulation_context_panel


import android.content.Context
import android.os.Parcel
import android.os.Parcelable
import android.transition.TransitionManager
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.content.res.ResourcesCompat
import com.calmperson.cellular_field_fragment.R
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelBinding
import com.calmperson.cellular_field_fragment.simulation_context_panel.edit_page.EditSimulationPage
import com.calmperson.cellular_field_fragment.simulation_context_panel.info_page.SimulationInfoPage
import com.calmperson.cellular_field_fragment.simulation_context_panel.statistics_page.SimulationStatisticsPage
import com.google.android.material.tabs.TabLayoutMediator

class SimulationContextPanel @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : FrameLayout(context, attrs) {

    val editPageController = EditSimulationPage(context)
    val statisticsPageController = SimulationStatisticsPage(context)
    val infoPageController = SimulationInfoPage(context)

    private val binding: SimulationContextPanelBinding = SimulationContextPanelBinding.inflate(LayoutInflater.from(context), this, true)
    private var isViewPagerOpen = true

    init {
        val adapter = SimulationContextPanelViewPagerAdapter(
            infoPage = infoPageController,
            editPage = editPageController,
            statisticsPage = statisticsPageController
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
            if (isViewPagerOpen) {
                hideViewPager()
            } else {
                showViewPager()
            }
        }
    }

    override fun onSaveInstanceState(): Parcelable {
        val superState = super.onSaveInstanceState()
        val savedState = SavedState(superState)
        savedState.isViewPageOpen = if (isViewPagerOpen) 1 else 0
        return savedState
    }

    override fun onRestoreInstanceState(state: Parcelable?) {
        if (state is SavedState) {
            super.onRestoreInstanceState(state.superState)
            isViewPagerOpen = state.isViewPageOpen == 1
            if (isViewPagerOpen) {
                showViewPager()
            } else {
                hideViewPager()
            }
        } else {
            super.onRestoreInstanceState(state)
        }
    }

    private fun showViewPager() {
        val root = binding.root
        val viewpager = binding.viewPager
        TransitionManager.endTransitions(root)

        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(viewpager.id, VISIBLE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)

        root.post {
            viewpager.visibility = VISIBLE
            viewpager.setCurrentItem(viewpager.currentItem, false)
            binding.showHideViewPagerButton.icon = ResourcesCompat.getDrawable(resources, R.drawable.caret_down, null)
            isViewPagerOpen = true
        }
    }

    private fun hideViewPager() {
        val root = binding.root
        val viewpager = binding.viewPager
        TransitionManager.endTransitions(root)

        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(viewpager.id, GONE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)

        root.post {
            viewpager.visibility = GONE
            binding.showHideViewPagerButton.icon = ResourcesCompat.getDrawable(resources, R.drawable.caret_up, null)
            isViewPagerOpen = false
        }
    }


    internal class SavedState : BaseSavedState {
        var isViewPageOpen: Int = 0

        constructor(superState: Parcelable?) : super(superState)
        private constructor(parcel: Parcel) : super(parcel) {
            isViewPageOpen = parcel.readInt()
        }

        override fun writeToParcel(out: Parcel, flags: Int) {
            super.writeToParcel(out, flags)
            out.writeInt(isViewPageOpen)
        }

        companion object {
            @JvmField
            val CREATOR: Parcelable.Creator<SavedState> =
                object : Parcelable.Creator<SavedState> {
                    override fun createFromParcel(parcel: Parcel) = SavedState(parcel)
                    override fun newArray(size: Int) = arrayOfNulls<SavedState?>(size)
                }
        }
    }

}