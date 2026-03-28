package com.calmperson.cellular_field_fragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.SurfaceHolder
import android.view.View
import android.view.ViewGroup
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.coroutineScope
import com.calmperson.cellular_field_fragment.celluar_field_context_panel.CellularFieldContextPanelController
import com.calmperson.cellular_field_fragment.create_simulation_dialog_framgnet.CreateSimulationDialogFragment
import com.calmperson.cellular_field_fragment.databinding.CellularFieldFragmentBinding
import com.calmperson.cellular_field_fragment.simulation_context_panel.SimulationContextPanelController
import com.calmperson.factory.api.CellularEngineFactory
import com.google.android.material.sidesheet.SideSheetDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.sample
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds


@AndroidEntryPoint
class CellularFieldFragment : Fragment(), SurfaceHolder.Callback, View.OnTouchListener {

    companion object {
        private val TAG = CellularFieldFragment::class.simpleName
    }

    @Inject
    lateinit var cellularEngineFactory: CellularEngineFactory

    private val viewModel: CellularFieldFragmentViewModel by viewModels()
    private val viewStateViewModel: ViewStateViewModel by viewModels()

    private lateinit var fieldNavigationSideSheetDialog: SideSheetDialog

    private val controller: CellularFieldController by lazy {
        CellularFieldController(viewModel, viewStateViewModel, cellularEngineFactory)
    }

    private lateinit var binding: CellularFieldFragmentBinding
    private lateinit var simulationContextPanelController: SimulationContextPanelController
    private lateinit var cellularFieldContextPanelController: CellularFieldContextPanelController
    private lateinit var actionBarController: ActionBarController

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = CellularFieldFragmentBinding.inflate(inflater, container, false)
        binding.surfaceView.holder?.addCallback(this)

        simulationContextPanelController = SimulationContextPanelController(
            fragment = this,
            binding = binding.simulationContextPanel,
            cellularFieldController = controller,
            fragmentViewModel = viewModel,
            viewStateViewModel = viewStateViewModel
        )
        cellularFieldContextPanelController = CellularFieldContextPanelController(
            fragment = this,
            binding = binding.cellularFieldContextPanel,
            cellularFieldController = controller,
            fragmentViewModel = viewModel,
            viewStateViewModel = viewStateViewModel
        )
        actionBarController = ActionBarController(
            fragment = this,
            binding = binding.actionBar,
            cellularFieldController = controller,
            fragmentViewModel = viewModel,
            viewStateViewModel = viewStateViewModel
        )

        fieldNavigationSideSheetDialog = SideSheetDialog(requireContext())
        fieldNavigationSideSheetDialog.setContentView(R.layout.cellular_field_navigation_side_sheet_dialog)

        setupMenu()

        return binding.root
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun surfaceCreated(holder: SurfaceHolder) {
        controller.onSurfaceCreated(holder)
        binding.surfaceView.setOnTouchListener(this)
        observeSelectedSimulation()
    }

    override fun surfaceDestroyed(p0: SurfaceHolder) {
        controller.onSurfaceDestroyed()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        controller.onSurfaceChanged(width, height)
    }

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    private fun observeSelectedSimulation() {
        controller.coroutineScope?.launch {
            viewModel.selectedSimulation.filterNotNull().onEach { simulation ->
                val isActive = controller.simulationRuntimeController?.isActive(simulation.id) ?: false
                withContext(Dispatchers.Main) {
                    actionBarController.updatePlayPauseIcon(play = !isActive)
                }
            }.filterNotNull().flatMapLatest { simulation ->
                simulation.statisticsBroadcast.flow.sample(100.milliseconds)
            }.onEach(simulationContextPanelController.statisticsPageController::updateSimpleStatistics).launchIn(this)
        }
    }

    private fun setupMenu() {
        val menuHost: MenuHost = requireActivity()
        menuHost.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menu.clear()

                val drawItem = menu.add("Draw")
                drawItem.setIcon(R.drawable.pencil_draw)
                drawItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM)
                drawItem.setOnMenuItemClickListener {
                    if (viewModel.isDrawModeEnabled.value) {
                        viewModel.disableDrawMode()
                    } else {
                        viewModel.enableDrawMode()
                    }
                    true
                }

                val settingsItem = menu.add("Settings")
                settingsItem.setIcon(R.drawable.settings)
                settingsItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM)
                settingsItem.setOnMenuItemClickListener {
                    if (viewStateViewModel.isSettingsPanelOpen.value) {
                        viewStateViewModel.closeSettingsPanel()
                    } else {
                        viewStateViewModel.openSettingsPanel()
                    }
                    true
                }

                val navigationItem = menu.add("Navigation")
                navigationItem.setIcon(R.drawable.compass)
                navigationItem.setShowAsAction(MenuItem.SHOW_AS_ACTION_IF_ROOM)
                navigationItem.setOnMenuItemClickListener {
                    if (fieldNavigationSideSheetDialog.isShowing) return@setOnMenuItemClickListener true
                    fieldNavigationSideSheetDialog.show()
                    true
                }
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return true
            }

        })
    }



    private var draggedSimulationId: Long? = null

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
                    if (viewModel.isDrawModeEnabled.value) return false
                    controller.coroutineScope?.launch {
                        controller.moveCamera(dX, -dY)
                    }
                    return true
                }

                override fun onDown(e: MotionEvent): Boolean {
                    return true
                }

                override fun onSingleTapUp(e: MotionEvent): Boolean {
                    controller.coroutineScope?.launch {
                        val (x, y) = controller.screenToWorld(e.x, e.y) ?: return@launch
                        val sp = controller.getSpatialGridAt(x.toInt(), y.toInt()) ?: run {
                            openCreateSimulationDialogFragment()
                            return@launch
                        }
                        if (viewModel.selectedSimulation.value == null || viewModel.selectedSimulation.value!!.id != sp.id) {
                            viewModel.selectSimulation(sp.id)
                        } else {
                            viewModel.selectSimulation(null)
                        }
                    }
                    return true
                }

                override fun onLongPress(e: MotionEvent) {
                    controller.coroutineScope?.launch {
                        val (x, y) = controller.screenToWorld(e.x, e.y) ?: return@launch
                        val spId =
                            controller.getSpatialGridAt(x.toInt(), y.toInt())?.id ?: return@launch
                        draggedSimulationId = spId
                    }
                }
            }
        )
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouch(view: View?, event: MotionEvent?): Boolean {
        if (event == null) return false

        val screenX = event.x
        val screenY = event.y

        suspend fun applyBuffer() {
            val simulationId = viewModel.selectedSimulation.value?.id ?: return
            controller.applyInputBuffer(simulationId)
        }

        suspend fun move(id: Long, screenX: Float, screenY: Float) {
            controller.screenToWorld(screenX, screenY)?.let { (x, y) ->
                controller.moveSpatialGrid(id, x.toInt(), y.toInt())
            }
        }

        suspend fun putCells(screenX: Float, screenY: Float) {
            if ((controller.getCameraZoom() ?: 0f) > 1f) {
                Log.i(TAG, "Drawing is not possible at a scale larger than 1:1.")
                return
            }

            controller.screenToWorld(screenX, screenY)?.let { (x, y) ->
                controller.putCells(x.toInt(), y.toInt())
            }
        }

        if (viewModel.isDrawModeEnabled.value) {
            controller.coroutineScope?.launch {
                when (event.actionMasked) {
                    MotionEvent.ACTION_UP,
                    MotionEvent.ACTION_CANCEL,
                    MotionEvent.ACTION_POINTER_UP -> applyBuffer()
                    else -> putCells(screenX, screenY)
                }
            }
            return true
        }

        // Drag mode
        controller.coroutineScope?.launch {
            when (event.actionMasked) {
                MotionEvent.ACTION_UP,
                MotionEvent.ACTION_CANCEL,
                MotionEvent.ACTION_POINTER_UP -> {
                    draggedSimulationId = null
                }
            }
            draggedSimulationId?.let { move(it, screenX, screenY) }
        }

        scaleGestureDetector.onTouchEvent(event)
        gestureDetector.onTouchEvent(event)

        return true
    }


    private fun openCreateSimulationDialogFragment() {
        val dialog = CreateSimulationDialogFragment()
        dialog.show(parentFragmentManager, CreateSimulationDialogFragment::class.simpleName)
    }

}



