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
import com.calmperson.cellularfieldfragment.arcfabmenu.FieldInteractionArcFabMenu
import com.calmperson.cellularfieldfragment.arcfabmenu.ToolsArcFabMenu
import com.calmperson.cellularfieldfragment.databinding.CellularFieldFragmentBinding
import com.calmperson.impl.render.geometry.FullscreenQuadImpl
import com.calmperson.impl.render.geometry.RectFrameImpl
import com.calmperson.impl.render.geometry.UnitQuadImpl
import com.calmperson.impl.render.open_gl.OpenGlContextImpl
import com.calmperson.impl.render.open_gl.OrthographicCameraImpl
import com.calmperson.impl.render.open_gl.ShaderProgramImpl
import com.calmperson.impl.render.render_entry_point.ProceduralGridRendererImpl
import com.calmperson.impl.render.render_entry_point.SimulationFrameRendererImpl
import com.calmperson.impl.render.render_entry_point.SimulationRendererImpl
import com.calmperson.render.RenderThread
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.launch
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors


@AndroidEntryPoint
public class CellularFieldFragment : Fragment(), SurfaceHolder.Callback {

    public companion object {
        private val TAG = CellularFieldFragment::class.simpleName
    }

    private lateinit var renderThread: RenderThread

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
        val initLatch = CountDownLatch(1)

        val executor = Executors.newSingleThreadExecutor { Thread(it, "OpenGLThread") }
        val dispatcher = executor.asCoroutineDispatcher()
        val job = SupervisorJob()
        val scope = CoroutineScope(dispatcher + job)

        scope.launch {
            val openGlContext = OpenGlContextImpl()
            openGlContext.initialize()
            openGlContext.setSurface(holder.surface)
            renderThread = RenderThread(
                threadContext = RenderThread.Context(
                    dispatcher = dispatcher,
                    executor = executor,
                    scope = scope,
                    job = job
                ),
                openGlContext = openGlContext,
                orthographicCamera = OrthographicCameraImpl(),
                simulationRenderer = SimulationRendererImpl(),
                simulationFrameRenderer = SimulationFrameRendererImpl(),
                proceduralGridRenderer = ProceduralGridRendererImpl(),
                fullscreenQuad = FullscreenQuadImpl(),
                unitQuad = UnitQuadImpl(),
                rectFrame = RectFrameImpl(),
                shaderCompiler = { vertex, fragment -> ShaderProgramImpl(vertex, fragment) },
                simulationProvider = viewModel.simulationManager,
                simulationBoundsProvider = viewModel.simulationBoundsManager
            )
            initLatch.countDown()
            renderThread.start()
        }

        initLatch.await()

        binding.surfaceView?.setOnTouchListener(
            CellularFieldOnTouchListener(
                this@CellularFieldFragment, renderThread, viewModel, requireContext(),
            )
        )
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        lifecycle.coroutineScope.launch(renderThread.dispatcher) {
            renderThread.resize(width, height)
        }
    }

    override fun surfaceDestroyed(p0: SurfaceHolder) {
        renderThread.destroy()
    }
}

