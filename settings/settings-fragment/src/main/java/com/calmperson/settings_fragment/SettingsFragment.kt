package com.calmperson.settings_fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.calmperson.gl.session.api.GlSession
import com.calmperson.resources.no_filter_array_adapter.NoFilterArrayAdapter
import com.calmperson.settings_fragment.SettingsFragmentViewModel.Companion.AVAILABLE_SPATIAL_GRID_SIZES
import com.calmperson.settings_fragment.databinding.SettingsFragmentBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@AndroidEntryPoint
class SettingsFragment : Fragment() {

    @Inject
    lateinit var glSession: GlSession

    private val viewmodel: SettingsFragmentViewModel by viewModels()

    private var _binding: SettingsFragmentBinding? = null
    private val binding: SettingsFragmentBinding
        get() = _binding ?: throw IllegalStateException()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = SettingsFragmentBinding.inflate(inflater, container, false)

        binding.showDebugInfoSwitch.setOnCheckedChangeListener { _, isChecked ->
            viewmodel.setDebugInfo(isChecked)
        }
        viewmodel.isDebugInfoEnabled
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { isChecked -> binding.showDebugInfoSwitch.isChecked = isChecked }
            .launchIn(viewLifecycleOwner.lifecycleScope)

        binding.showGridSwitch.setOnCheckedChangeListener { _, isChecked ->
            viewmodel.setGrid(isChecked)
        }
        viewmodel.isGridEnabled
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { isChecked -> binding.showGridSwitch.isChecked = isChecked }
            .launchIn(viewLifecycleOwner.lifecycleScope)


        val autoComplete = binding.spatialGridSizeSelectorAutoCompleteTextView
        autoComplete.setOnItemClickListener { parent, _, position, _ ->
            val item = parent.adapter.getItem(position) as SpatialGridSizeSelectorItem
            viewmodel.setSpatialGridSizeSelectorItem(item)
            autoComplete.setText(item.text.asString(requireContext()))
        }
        val adapter = NoFilterArrayAdapter(
            requireContext(),
            com.calmperson.resources.R.layout.drop_down_menu_item,
            AVAILABLE_SPATIAL_GRID_SIZES.takeLastWhile { it.value <= glSession.maxAvailableTextureSize }
        )
        autoComplete.setAdapter(adapter)

        viewmodel.spatialGridSize
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .map { item -> item.text.asString(requireContext()) }
            .onEach { text ->
                if (autoComplete.text.toString() == text) return@onEach
                autoComplete.setText(text)
            }.launchIn(viewLifecycleOwner.lifecycleScope)

        return binding.root
    }

    override fun onDestroyView()  {
        super.onDestroyView()
        _binding = null
    }

}