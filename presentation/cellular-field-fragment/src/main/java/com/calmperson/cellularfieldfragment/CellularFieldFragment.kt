package com.calmperson.cellularfieldfragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.SurfaceHolder
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.coroutineScope
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.api.gl.executor.OnRenderGlContextExecutor
import com.calmperson.cellularfieldfragment.arcfabmenu.FieldInteractionArcFabMenu
import com.calmperson.cellularfieldfragment.arcfabmenu.ToolsArcFabMenu
import com.calmperson.cellularfieldfragment.databinding.CellularFieldFragmentBinding
import com.calmperson.render.api.RenderThread
import dagger.Lazy
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject


@AndroidEntryPoint
public class CellularFieldFragment : Fragment(), SurfaceHolder.Callback {

    public companion object {
        private val TAG = CellularFieldFragment::class.simpleName
    }

    @Inject
    public lateinit var onRenderGlContextExecutor: OnRenderGlContextExecutor
    @Inject
    public lateinit var offRenderGlContextExecutor: OffRenderGlContextExecutor
    @Inject
    public lateinit var renderThread: Lazy<RenderThread>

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
        binding.surfaceView?.holder?.addCallback(this)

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


    @SuppressLint("ClickableViewAccessibility")
    override fun surfaceCreated(holder: SurfaceHolder) {
        onRenderGlContextExecutor.initialize(holder.surface)
        offRenderGlContextExecutor.initialize(onRenderGlContextExecutor.glContext)

        viewModel.load_test_data()

        renderThread.get().start()

        binding.surfaceView?.setOnTouchListener(
            CellularFieldOnTouchListener(
                this@CellularFieldFragment, renderThread.get(), viewModel, requireContext(),
            )
        )
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        lifecycle.coroutineScope.launch {
            renderThread.get().resize(width, height)
        }
    }

    override fun surfaceDestroyed(p0: SurfaceHolder) {
        renderThread.get().destroy()
    }
}

