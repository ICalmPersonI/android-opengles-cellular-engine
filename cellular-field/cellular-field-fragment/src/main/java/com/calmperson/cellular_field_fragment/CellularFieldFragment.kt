package com.calmperson.cellular_field_fragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.SurfaceHolder
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.coroutineScope
import com.calmperson.cellular_field_fragment.arc_fab_menu.FieldInteractionArcFabMenu
import com.calmperson.cellular_field_fragment.arc_fab_menu.ToolsArcFabMenu
import com.calmperson.cellular_field_fragment.databinding.CellularFieldFragmentBinding
import com.calmperson.factory.api.CellularEngineFactory
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject


@AndroidEntryPoint
class CellularFieldFragment : Fragment(), SurfaceHolder.Callback, View.OnTouchListener {

    companion object {
        private val TAG = CellularFieldFragment::class.simpleName
    }

    @Inject
    lateinit var cellularEngineFactory: CellularEngineFactory

    private val viewModel: CellularFieldFragmentViewModel by viewModels()

    private val controller: CellularFieldController by lazy {
        CellularFieldController(viewModel, cellularEngineFactory)
    }

    private lateinit var fieldInteractionMenu: FieldInteractionArcFabMenu
    private lateinit var toolsArcFabMenu: ToolsArcFabMenu

    private lateinit var binding: CellularFieldFragmentBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = CellularFieldFragmentBinding.inflate(inflater, container, false)
        binding.surfaceView.holder?.addCallback(this)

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
        controller.onSurfaceCreated(holder)
        binding.surfaceView.setOnTouchListener(this)
    }

    override fun surfaceDestroyed(p0: SurfaceHolder) {
        controller.onSurfaceDestroyed()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        controller.onSurfaceChanged(width, height)
    }

    private val scaleGestureDetector by lazy {
        ScaleGestureDetector(
            requireContext(),
            object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                override fun onScale(detector: ScaleGestureDetector): Boolean {
                    val scale = detector.scaleFactor
                    lifecycle.coroutineScope.launch {
                        controller.scaleCameraZoom(scale)
                    }
                    return true
                }
            }
        )
    }

    private val gestureDetector by lazy {
        GestureDetector(
            requireContext(),
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onScroll(e1: MotionEvent?, e2: MotionEvent, dX: Float, dY: Float): Boolean {
                    lifecycle.coroutineScope.launch {
                        controller.moveCamera(dX, -dY)
                    }
                    return true
                }

                override fun onLongPress(e: MotionEvent) {
                    openSimulationControlOrCreateSimulationDialog(e.x, e.y)
                }
            }
        )
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouch(view: View?, event: MotionEvent?): Boolean {
        if (event == null) return false
        val screenX = event.x
        val screenY = event.y

        when (event.actionMasked) {
            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL,
            MotionEvent.ACTION_POINTER_UP -> {
                viewModel.selectedSpatialGridId = null
                lifecycle.coroutineScope.launch {
                    controller.applyDirtySpatialGridInputBuffers()
                }
                return true
            }
        }

        when (viewModel.fieldMode) {
            FieldMode.MOVE -> {
                viewModel.selectedSpatialGridId?.let {
                    move(it, screenX, screenY)
                }
                scaleGestureDetector.onTouchEvent(event)
                gestureDetector.onTouchEvent(event)
            }

            FieldMode.DRAW -> {
                putCells(screenX, screenY)
            }

            else -> {
            }
        }

        return true
    }

    private fun move(id: Long, screenX: Float, screenY: Float) {
        lifecycle.coroutineScope.launch {
            controller.screenToWorld(screenX, screenY)?.let { (x, y) ->
                controller.moveSpatialGrid(id, x.toInt(), y.toInt())
            }
        }
    }

    private fun openSimulationControlOrCreateSimulationDialog(screenX: Float, screenY: Float) {
        lifecycle.coroutineScope.launch {
            val spatialGrid = controller.screenToWorld(screenX, screenY)?.let { (x, y) ->
                controller.getSpatialGridAt(x.toInt(), y.toInt())
            }
            val simulationRuntimeController = controller.simulationRuntimeController

            if (spatialGrid != null && simulationRuntimeController != null) {
                //viewModel.selectedSpatialGridId = spatialGrid.id

                val spId = spatialGrid.id
                if (simulationRuntimeController.isActive(spId)) {
                    simulationRuntimeController.stop(spId)
                } else {
                    simulationRuntimeController.start(spId, CellularFieldController.DEFAULT_TILE_SIZE)
                }

               /*
                val simId = bounds.id
                viewModel.updateCellStateCount(simId)

                */

            }

            /*
            if (simulation != null) {
                openSimulationControlDialog(x, y)
            } else {
                openCreateNewSimulationDialog(x, y)
            }
             */
        }
    }

    private fun openSimulationControlDialog(worldX: Int, worldY: Int) {
        SimulationControlDialogFragment.newInstance(
            worldX, worldY
        ).show(parentFragmentManager, TAG)
    }

    private fun openCreateNewSimulationDialog(worldX: Int, worldY: Int) {
        CreateNewSimulationDialogFragment.newInstance(
            worldX, worldY
        ).show(parentFragmentManager, TAG)
    }

    private fun putCells(screenX: Float, screenY: Float) {
        lifecycle.coroutineScope.launch {
            if ((controller.getCameraZoom() ?: 0f) > 1f) {
                Log.i(TAG, "Drawing is not possible at a scale larger than 1:1.")
                return@launch
            }

            controller.screenToWorld(screenX, screenY)?.let { (x, y) ->
                controller.putCells(x.toInt(), y.toInt())
            }

        }
    }

}



