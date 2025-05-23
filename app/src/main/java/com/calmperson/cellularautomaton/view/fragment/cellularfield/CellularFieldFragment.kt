package com.calmperson.cellularautomaton.view.fragment.cellularfield

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.badlogic.gdx.backends.android.AndroidFragmentApplication
import com.calmperson.arcfabmenu.ButtonConfig
import com.calmperson.cellularautomaton.R
import com.calmperson.cellularautomaton.databinding.CellularFieldFragmentBinding
import dagger.android.support.AndroidSupportInjection
import javax.inject.Inject

class CellularFieldFragment : Fragment(), AndroidFragmentApplication.Callbacks {

    companion object {
        private val TAG = this::class.simpleName
    }

    private lateinit var binding: CellularFieldFragmentBinding

    @Inject
    lateinit var factory: ViewModelProvider.Factory

    private val viewModel: CellularFieldFragmentViewModel by lazy {
        ViewModelProvider(this, factory)[CellularFieldFragmentViewModel::class.java]
    }

    override fun onAttach(context: Context) {
        AndroidSupportInjection.inject(this)
        super.onAttach(context)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = CellularFieldFragmentBinding.inflate(inflater, container, false)

        val imgs = listOf(
            R.drawable.play,
            R.drawable.pause,
            R.drawable.move,
            R.drawable.pencil
        )

        val leftButtonList = List(5) { i ->
            ButtonConfig(
                icon = ContextCompat.getDrawable(requireContext(), imgs.random()),
                onClick = { }
            )
        }

        binding.leftArcFabMenu.setButtons(leftButtonList)
        binding.rightArcFabMenu.setButtons(leftButtonList)


        /*
        binding.startStopButton.setOnClickListener {
            val icon: Drawable?
            if (viewModel.isRunning()) {
                viewModel.stop()
                icon = ContextCompat.getDrawable(requireContext(), R.drawable.play)
            } else {
                viewModel.start()
                icon = ContextCompat.getDrawable(requireContext(), R.drawable.pause)
            }
            binding.startStopButton.setImageDrawable(icon)
        }

         */

        /*
        binding.changeModeButton.setOnClickListener {
            val icon: Drawable?
            if (viewModel.fieldMode == FiledMode.MOVE) {
                viewModel.fieldMode = FiledMode.DRAW
                icon = ContextCompat.getDrawable(requireContext(), R.drawable.pencil)
            } else {
                viewModel.fieldMode = FiledMode.MOVE
                icon = ContextCompat.getDrawable(requireContext(), R.drawable.move)
            }
            binding.changeModeButton.setImageDrawable(icon)
        }

         */

        binding.cellBrushSizeSlider.addOnChangeListener { _, value, _ ->
            viewModel.cellBrushSize = value.toInt()
        }

        return binding.root
    }

    override fun exit() {

    }
}