package com.calmperson.settings_fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityNodeInfo
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.calmperson.gl.session.api.GlSession
import com.calmperson.settings_fragment.databinding.SettingsFragmentBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import com.calmperson.resources.R
import com.calmperson.settings_fragment.selector_item.DebugInfoVisibilitySelectorItem
import com.calmperson.settings_fragment.selector_item.GridVisibilitySelectorItem
import com.calmperson.spatial_grid.api.SpatialGridManager.Companion.AVAILABLE_SPATIAL_GRID_SIZES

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

        binding.gridVisibilitySelector.setOnClickListener {
            viewmodel.isGridVisibilitySelectorExpanded(
                isExpanded = !viewmodel.isGridVisibilitySelectorExpanded.value
            )
        }
        binding.gridVisibilitySelector.setOnOptionClickListener { position ->
            val item = viewmodel.gridVisibilitySelectorItems.value[position]
            when (item) {
                is GridVisibilitySelectorItem.Disabled -> viewmodel.setGrid(false)
                is GridVisibilitySelectorItem.Enabled -> viewmodel.setGrid(true)
            }
        }

        binding.debugInfoVisibilitySelector.setOnClickListener {
            viewmodel.isDebugInfoVisibilitySelectorExpanded(
                isExpanded = !viewmodel.isDebugInfoVisibilitySelectorExpanded.value
            )
        }
        binding.debugInfoVisibilitySelector.setOnOptionClickListener { position ->
            val item = viewmodel.debugInfoVisibilitySelectorItems.value[position]
            when (item) {
                is DebugInfoVisibilitySelectorItem.Disabled -> viewmodel.setDebugInfo(false)
                is DebugInfoVisibilitySelectorItem.Enabled -> viewmodel.setDebugInfo(true)
            }
        }

        val optionsCount = AVAILABLE_SPATIAL_GRID_SIZES.filter { size -> size < glSession.maxAvailableTextureSize }.size
        binding.spatialGridSizeSelector.setOptionsCount(optionsCount)
        binding.spatialGridSizeSelector.setOnClickListener {
            viewmodel.isSpatialGridSizeSelectorExpanded(
                isExpanded = !viewmodel.isSpatialGridSizeSelectorExpanded.value
            )
        }
        binding.spatialGridSizeSelector.setOnOptionClickListener { position ->
            val item = viewmodel.spatialGridSizeSelectorItems.value[position]
            viewmodel.setSpatialGridSize(item.size)
        }

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewmodel.isGridVisibilitySelectorExpanded
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { isExpanded ->
                val selector = binding.gridVisibilitySelector
                if (isExpanded) { selector.expand(binding.root) } else { selector.collapse(binding.root) }
            }.launchIn(viewLifecycleOwner.lifecycleScope)
        viewmodel.isDebugInfoVisibilitySelectorExpanded
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { isExpanded ->
                val selector = binding.debugInfoVisibilitySelector
                if (isExpanded) { selector.expand(binding.root) } else { selector.collapse(binding.root) }
            }.launchIn(viewLifecycleOwner.lifecycleScope)
        viewmodel.isSpatialGridSizeSelectorExpanded
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { isExpanded ->
                val selector = binding.spatialGridSizeSelector
                if (isExpanded) { selector.expand(binding.root) } else { selector.collapse(binding.root) }
            }.launchIn(viewLifecycleOwner.lifecycleScope)


        viewmodel.gridVisibilitySelectorItems
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach(binding.gridVisibilitySelector::updateOptions)
            .launchIn(viewLifecycleOwner.lifecycleScope)
        viewmodel.debugInfoVisibilitySelectorItems
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach(binding.debugInfoVisibilitySelector::updateOptions)
            .launchIn(viewLifecycleOwner.lifecycleScope)
        viewmodel.spatialGridSizeSelectorItems
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { items ->
                val filtered = items.filter { item -> item.size < glSession.maxAvailableTextureSize }
                binding.spatialGridSizeSelector.updateOptions(filtered)
            }.launchIn(viewLifecycleOwner.lifecycleScope)

        viewmodel.isGridEnabled
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { isEnabled ->
                binding.gridVisibilitySelector.setHelpingText(
                    if (isEnabled) R.string.enabled else R.string.disabled
                )
            }.launchIn(viewLifecycleOwner.lifecycleScope)
        viewmodel.isDebugInfoEnabled
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { isEnabled ->
                binding.debugInfoVisibilitySelector.setHelpingText(
                    if (isEnabled) R.string.enabled else R.string.disabled
                )
            }.launchIn(viewLifecycleOwner.lifecycleScope)
        viewmodel.spatialGridSize
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { size ->
                binding.spatialGridSizeSelector.setHelpingText("${size}x${size}")
            }.launchIn(viewLifecycleOwner.lifecycleScope)


        binding.gridVisibilitySelector.accessibilityDelegate(
            isExpanded = viewmodel.isGridVisibilitySelectorExpanded,
            expand = { viewmodel.isGridVisibilitySelectorExpanded(true) },
            collapse = { viewmodel.isGridVisibilitySelectorExpanded(false) }
        )

        binding.debugInfoVisibilitySelector.accessibilityDelegate(
            isExpanded = viewmodel.isDebugInfoVisibilitySelectorExpanded,
            expand = { viewmodel.isDebugInfoVisibilitySelectorExpanded(true) },
            collapse = { viewmodel.isDebugInfoVisibilitySelectorExpanded(false) }
        )

        binding.spatialGridSizeSelector.accessibilityDelegate(
            isExpanded = viewmodel.isSpatialGridSizeSelectorExpanded,
            expand = { viewmodel.isSpatialGridSizeSelectorExpanded(true) },
            collapse = { viewmodel.isSpatialGridSizeSelectorExpanded(false) }
        )
    }

    override fun onDestroyView()  {
        super.onDestroyView()
        _binding = null
    }

    private fun SettingsItem.accessibilityDelegate(
        isExpanded: StateFlow<Boolean>,
        collapse: () -> Unit,
        expand: () -> Unit
    ) {
        this.accessibilityDelegate = object : View.AccessibilityDelegate() {
            override fun onInitializeAccessibilityNodeInfo(host: View, info: AccessibilityNodeInfo) {
                super.onInitializeAccessibilityNodeInfo(host, info)
                if (isExpanded.value) {
                    info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_COLLAPSE)
                } else {
                    info.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_EXPAND)
                }
            }

            override fun performAccessibilityAction(host: View, action: Int, args: Bundle?): Boolean {
                return when (action) {
                    AccessibilityNodeInfo.AccessibilityAction.ACTION_EXPAND.id -> {
                        expand.invoke()
                        true
                    }
                    AccessibilityNodeInfo.AccessibilityAction.ACTION_COLLAPSE.id -> {
                        collapse.invoke()
                        true
                    }
                    else -> super.performAccessibilityAction(host, action, args)
                }
            }
        }
    }

}