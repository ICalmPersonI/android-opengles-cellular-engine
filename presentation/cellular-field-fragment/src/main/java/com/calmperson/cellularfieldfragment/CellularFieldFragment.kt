package com.calmperson.cellularfieldfragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.badlogic.gdx.backends.android.AndroidFragmentApplication
import com.calmperson.cellularfieldfragment.arcfabmenu.FieldInteractionArcFabMenu
import com.calmperson.cellularfieldfragment.arcfabmenu.ToolsArcFabMenu
import com.calmperson.cellularfieldfragment.databinding.CellularFieldFragmentBinding
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
public class CellularFieldFragment : Fragment(), AndroidFragmentApplication.Callbacks {

    public companion object {
        private val TAG = CellularFieldFragment::class.simpleName
    }

    private lateinit var binding: CellularFieldFragmentBinding

    private val viewModel: CellularFieldFragmentViewModel by viewModels()

    private lateinit var fieldInteractionMenu: FieldInteractionArcFabMenu
    private lateinit var toolsArcFabMenu: ToolsArcFabMenu

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = CellularFieldFragmentBinding.inflate(inflater, container, false)

        fieldInteractionMenu = FieldInteractionArcFabMenu(
            fragment = this,
            arcFabMenu = binding.fieldInteractionArcFabMenu,
            viewModel = viewModel
        )
        toolsArcFabMenu = ToolsArcFabMenu(
            fragment = this,
            binding = binding,
            viewModel = viewModel
        ).also { it.observeIsRunning.invoke() }

        binding.cellBrushSizeSlider.setOnValueChangeListener { value ->
            viewModel.cellBrushSize = value.toInt()
        }
        binding.updateRateSlider.setOnValueChangeListener { value ->
            //viewModel.scaleUpdateRate(value.toInt())
        }

        return binding.root
    }

    override fun exit() {
    }
}

