package com.calmperson.cellular_field_fragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.transition.TransitionManager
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
import android.view.View.GONE
import android.view.View.VISIBLE
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.repeatOnLifecycle
import com.calmperson.cellular_field_fragment.create_simulation_dialog_framgnet.CreateSimulationDialogFragment
import com.calmperson.cellular_field_fragment.databinding.CellularFieldFragmentBinding
import com.calmperson.factory.api.CellularEngineFactory
import com.calmperson.toolbar_provider.ToolbarProvider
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

    private lateinit var fieldNavigationSideSheetDialog: SideSheetDialog

    private val controller: CellularFieldController by lazy {
        CellularFieldController(viewModel, cellularEngineFactory)
    }

    private lateinit var binding: CellularFieldFragmentBinding

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = CellularFieldFragmentBinding.inflate(inflater, container, false)
        binding.surfaceView.holder?.addCallback(this)

        fieldNavigationSideSheetDialog = SideSheetDialog(requireContext())
        fieldNavigationSideSheetDialog.setContentView(R.layout.cellular_field_navigation_side_sheet_dialog)

        setupMenu()
        setupCellularFieldContextPanel()
        setupSimulationContextPanel()
        setupSimulationActionBar()

        observeIsDrawModeEnabled()
        observeCellBrushSize()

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
        binding.root.post {
            controller.coroutineScope?.launch {
                viewModel.selectedSimulation.onEach { simulation ->
                    val toolbar = (requireActivity() as ToolbarProvider).getToolbar()
                    if (simulation == null) {
                        toolbar.title = "Click on simulation"
                        hideSimulationContextPanel()
                    } else {
                        toolbar.title = simulation.toString()
                        showSimulationContextPanel()
                    }
                }.onEach { simulation ->
                    if (simulation == null) {
                        hideSimulationActionBar()
                    } else {
                        showSimulationActionBar()
                    }
                }.filterNotNull().onEach { simulation ->
                    val isActive = controller.simulationRuntimeController?.isActive(simulation.id) ?: false
                    withContext(Dispatchers.Main) {
                        binding.simulationActionBar.updatePlayPauseIcon(play = !isActive)
                    }
                }.flatMapLatest { simulation ->
                    simulation.statisticsBroadcast.flow.sample(100.milliseconds)
                }.onEach(binding.simulationContextPanel.statisticsPageController::updateSimpleStatistics).launchIn(this)
            }
        }
    }

    private fun observeCellBrushSize() {
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.cellBrushSize.onEach {
                    binding.cellularFieldContextPanel.scaleCellBrushSliderView()
                }.launchIn(this)
            }
        }
    }

    private fun observeIsDrawModeEnabled() {
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.isDrawModeEnabled.onEach { isEnabled ->
                    if (isEnabled) {
                        binding.cellularFieldContextPanel.showDrawModePanel()
                    } else {
                        binding.cellularFieldContextPanel.hideDrawModePanel()
                    }
                }.launchIn(this)
            }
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
                    val isOpen = binding.cellularFieldContextPanel.isSettingsPanelOpen()
                    if (isOpen) {
                        binding.cellularFieldContextPanel.hideSettingsPanel()
                    } else {
                        binding.cellularFieldContextPanel.showSettingsPanel()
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

    private fun setupCellularFieldContextPanel() {
        binding.simulationContextPanel.statisticsPageController.setCharOnRefreshListener {
            controller.coroutineScope?.launch {
                viewModel.selectedSimulation.value?.id?.let { id ->
                    val count = IntArray(256)
                    controller.requestByteBuffer(id)?.forEach { cellStateId ->
                        count[cellStateId.toUByte().toInt()]++
                    }
                    val colors = controller.getCellStateColorTable(id) ?: return@launch
                    val data = count.mapIndexed { index, value -> Pair(value, colors[index]) }
                    withContext(Dispatchers.Main) { binding.simulationContextPanel.statisticsPageController.updateChartData(data) }
                }
                binding.simulationContextPanel.statisticsPageController.setChartContainerRefreshing(false)
            }
        }

        binding.cellularFieldContextPanel.setStateFlowForCellBrushSideSlider(viewModel.cellBrushSize)
    }

    private fun setupSimulationContextPanel() {

    }

    private fun setupSimulationActionBar() {
        binding.simulationActionBar.setOnPausePlayButtonClickListener {
            val simId = viewModel.selectedSimulation.value?.id
            val simulationRuntimeController = controller.simulationRuntimeController
            if (simId == null || simulationRuntimeController == null) return@setOnPausePlayButtonClickListener
            controller.coroutineScope?.launch {
                val isActive = simulationRuntimeController.isActive(simId)
                if (isActive) {
                    simulationRuntimeController.stop(simId)
                    withContext(Dispatchers.Main) { binding.simulationActionBar.updatePlayPauseIcon(play = true) }
                } else {
                    simulationRuntimeController.start(simId, CellularFieldController.DEFAULT_TILE_SIZE)
                    withContext(Dispatchers.Main) { binding.simulationActionBar.updatePlayPauseIcon(play = false) }
                }
            }
        }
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

    private fun showSimulationContextPanel() {
        val root = binding.root
        val panel = binding.simulationContextPanel
        TransitionManager.endTransitions(root)

        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(panel.id, VISIBLE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)

        root.post {
            panel.visibility = VISIBLE
        }
    }

    private fun hideSimulationContextPanel() {
        val root = binding.root
        val panel = binding.simulationContextPanel
        TransitionManager.endTransitions(root)

        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(panel.id, GONE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)

        root.post {
            panel.visibility = GONE
        }
    }


    private fun showSimulationActionBar() {
        val root = binding.root
        val panel = binding.simulationActionBar
        TransitionManager.endTransitions(root)

        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(panel.id, VISIBLE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)

        root.post {
            panel.visibility = VISIBLE
        }
    }

    private fun hideSimulationActionBar() {
        val root = binding.root
        val panel = binding.simulationActionBar
        TransitionManager.endTransitions(root)

        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(panel.id, GONE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)

        root.post {
            panel.visibility = GONE
        }
    }

}



