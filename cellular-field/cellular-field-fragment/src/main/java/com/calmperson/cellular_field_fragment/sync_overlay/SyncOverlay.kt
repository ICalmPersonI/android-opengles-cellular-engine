package com.calmperson.cellular_field_fragment.sync_overlay

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.transition.Fade
import androidx.transition.TransitionManager
import androidx.transition.TransitionSet
import com.calmperson.cellular_field_fragment.databinding.SyncOverlayBinding

class SyncOverlay @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    sealed interface State {
        data object Syncing : State
        data object Ready : State
    }

    private val binding = SyncOverlayBinding.inflate(LayoutInflater.from(context), this)

    private val transitionSet = TransitionSet().apply {
        addTransition(Fade())
        duration = 250L
    }

    fun setState(state: State) {
        TransitionManager.beginDelayedTransition(this, transitionSet)
        visibility = when (state) {
            State.Syncing -> VISIBLE
            State.Ready -> GONE
        }
    }
}