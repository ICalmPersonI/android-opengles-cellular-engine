package com.calmperson.cellular_field_fragment

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.util.TypedValue
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.SurfaceHolder
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.transition.TransitionManager
import com.calmperson.cellular_field_fragment.databinding.CellularFieldFragmentBinding
import com.calmperson.factory.api.CellularEngineFactory
import com.calmperson.simulation.api.Simulation
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.interfaces.datasets.IBarDataSet
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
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

    private lateinit var binding: CellularFieldFragmentBinding

    private var isSimulationControlPanelDrawSliders = true
    private var isSimulationControlPanelOpen = true
    private var isChartPanelOpen = false

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = CellularFieldFragmentBinding.inflate(inflater, container, false)
        binding.surfaceView.holder?.addCallback(this)


        binding.simulationControlPanel.playPauseButton.setOnClickListener {
            val simId = viewModel.selectedSimulation.value?.id
            val simulationRuntimeController = controller.simulationRuntimeController
            if (simId == null || simulationRuntimeController == null) return@setOnClickListener

            viewLifecycleOwner.lifecycle.coroutineScope.launch {
                val isActive = simulationRuntimeController.isActive(simId)
                changePlayPauseButtonIcon(!isActive)
                if (isActive) {
                    simulationRuntimeController.stop(simId)
                    binding.simulationControlPanel.playPauseButton.icon =
                        ResourcesCompat.getDrawable(resources, R.drawable.play, null)
                } else {
                    simulationRuntimeController.start(
                        simId,
                        CellularFieldController.DEFAULT_TILE_SIZE
                    )
                    binding.simulationControlPanel.playPauseButton.icon =
                        ResourcesCompat.getDrawable(resources, R.drawable.pause, null)
                }
            }
        }

        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.selectedSimulationDrawMode.onEach { isEnabled ->
                    if (isEnabled) {
                        openSimulationControlPanelDrawSliders()
                    } else {
                        closeSimulationControlPanelDrawSliders()
                    }
                }.launchIn(this)
            }
        }

        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            var prev: Simulation? = null
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.selectedSimulation.onEach { simulation ->
                    prev?.statisticsBroadcast?.unsubscribe()
                    if (simulation == null) {
                        closeSimulationControlPanel()
                    } else {
                        val controller = controller.simulationRuntimeController ?: return@onEach
                        binding.simulationControlPanel.simulationName = simulation.toString()
                        openSimulationControlPanel()
                        changePlayPauseButtonIcon(!controller.isActive(simulation.id))
                        simulation.statisticsBroadcast.subscribe { genNumber, lastGenDuration, averageGenDuration, generationsPerSecond ->
                            with(binding.simulationControlPanel.simulationSimpleStatisticsPanel) {
                                this.generationNumber = genNumber.toString()
                                this.lastGenerationTime = "${lastGenDuration}ms"
                                this.averageGenerationTime = "${averageGenDuration}ms"
                                this.generationsPerSecond = generationsPerSecond.toString()
                            }
                        }
                    }
                    prev = simulation
                }.launchIn(this)
            }
        }

        binding.simulationControlPanel.drawButton.setOnClickListener {
            if (viewModel.selectedSimulationDrawMode.value) {
                viewModel.disableDrawMode()
            } else {
                viewModel.enableDrawMode()
            }
        }

        binding.simulationControlPanel.simulationFrequencyScaleSlider.valueFrom = 1f
        binding.simulationControlPanel.simulationFrequencyScaleSlider.valueTo = 10f
        binding.simulationControlPanel.simulationFrequencyScaleSlider.stepSize = 1f
        binding.simulationControlPanel.simulationFrequencyScale = viewModel.simulationFrequencyScale
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.simulationFrequencyScale.onEach { scaleFactor ->
                    controller.scaleOffRenderProcessorFrequency(scaleFactor.toFloat())
                }.launchIn(this)
            }
        }


        initSimulationControlPanelDrawSliders()

        binding.simulationControlPanel.simulationDetailsStatisticsChart.barChart.setupChart()
        binding.simulationControlPanel.simulationDetailsStatisticsChart.barChart.configChart()
        binding.simulationControlPanel.simulationDetailsStatisticsChart.root.setOnRefreshListener {
            viewLifecycleOwner.lifecycle.coroutineScope.launch {
                viewModel.selectedSimulation.value?.id?.let { id ->
                    val count = IntArray(256)
                    controller.requestByteBuffer(id)?.forEach {
                        count[it.toUByte().toInt()]++
                    }
                    val colors = controller.getCellStateColorTable(id) ?: return@launch
                    val data = count.mapIndexed { index, value -> Pair(value, colors[index]) }
                    updateChartData(data)
                }
                binding.simulationControlPanel.simulationDetailsStatisticsChart.root.isRefreshing = false
            }
        }

        binding.simulationControlPanel.openChartButton.setOnClickListener {
            if (isChartPanelOpen) {
                closeChartPanel()
            } else {
                openChartPanel()
            }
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

    private fun changePlayPauseButtonIcon(play: Boolean) =
        with(binding.simulationControlPanel.playPauseButton) {
            icon = if (play) {
                ResourcesCompat.getDrawable(resources, R.drawable.play, null)
            } else {
                ResourcesCompat.getDrawable(resources, R.drawable.pause, null)
            }
        }


    private fun initSimulationControlPanelDrawSliders() {
        with(binding.simulationControlPanel.simulationControlPanelDrawSliders) {
            this.cellBrushSize = viewModel.cellBrushSize
            this.cellBrushSizeSlider.valueFrom = 1f
            this.cellBrushSizeSlider.valueTo = 10f
            this.cellBrushSizeSlider.stepSize = 1f

            this.cellBrushStateId = viewModel.cellBrushStateId
            this.cellStateIdSlider.valueFrom = 0f
            this.cellStateIdSlider.valueTo = 255f
            this.cellStateIdSlider.stepSize = 1f
        }
    }

    private fun openChartPanel() {
        if (isChartPanelOpen) return

        val root = binding.simulationControlPanel.root as ConstraintLayout
        val panel = binding.simulationControlPanel.simulationDetailsStatisticsChart.root
        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(panel.id, View.VISIBLE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)

        isChartPanelOpen = true
    }

    private fun closeChartPanel() {
        if (!isChartPanelOpen) return
        val root = binding.simulationControlPanel.root as ConstraintLayout
        val panel = binding.simulationControlPanel.simulationDetailsStatisticsChart.root
        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(panel.id, View.GONE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)

        isChartPanelOpen = false
    }

    private fun openSimulationControlPanelDrawSliders() {
        if (isSimulationControlPanelDrawSliders) return

        val root = binding.simulationControlPanel.root as ConstraintLayout
        val panel = binding.simulationControlPanel.simulationControlPanelDrawSliders.root
        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(panel.id, View.VISIBLE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)

        isSimulationControlPanelDrawSliders = true
    }

    private fun closeSimulationControlPanelDrawSliders() {
        if (!isSimulationControlPanelDrawSliders) return
        val root = binding.simulationControlPanel.root as ConstraintLayout
        val panel = binding.simulationControlPanel.simulationControlPanelDrawSliders.root
        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(panel.id, View.GONE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)

        isSimulationControlPanelDrawSliders = false
    }

    private fun openSimulationControlPanel() {
        if (isSimulationControlPanelOpen) return
        val panel = binding.simulationControlPanel.root
        panel.post {
            panel.animate().translationYBy(panel.height.toFloat())
                .setDuration(300)
                .withStartAction { panel.visibility = View.VISIBLE }
                .start()
        }
        isSimulationControlPanelOpen = true
    }

    private fun closeSimulationControlPanel() {
        if (!isSimulationControlPanelOpen) return
        val panel = binding.simulationControlPanel.root
        panel.post {
            panel.animate().translationY(-panel.height.toFloat())
                .setDuration(300)
                .withEndAction { panel.visibility = View.GONE }
                .start()
        }
        isSimulationControlPanelOpen = false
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

                override fun onScroll(
                    e1: MotionEvent?,
                    e2: MotionEvent,
                    dX: Float,
                    dY: Float
                ): Boolean {
                    if (viewModel.selectedSimulationDrawMode.value) return false
                    lifecycle.coroutineScope.launch {
                        controller.moveCamera(dX, -dY)
                    }
                    return true
                }

                override fun onDown(e: MotionEvent): Boolean {
                    return true
                }

                override fun onSingleTapUp(e: MotionEvent): Boolean {
                    lifecycle.coroutineScope.launch {
                        val (x, y) = controller.screenToWorld(e.x, e.y) ?: return@launch
                        val spId =
                            controller.getSpatialGridAt(x.toInt(), y.toInt())?.id ?: return@launch
                        if (viewModel.selectedSimulation.value == null || viewModel.selectedSimulation.value!!.id != spId) {
                            viewModel.selectSimulation(spId)
                        } else {
                            viewModel.selectSimulation(null)
                        }
                    }
                    return true
                }

                override fun onLongPress(e: MotionEvent) {
                    lifecycle.coroutineScope.launch {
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

        if (viewModel.selectedSimulationDrawMode.value) {
            when (event.actionMasked) {
                MotionEvent.ACTION_UP,
                MotionEvent.ACTION_CANCEL,
                MotionEvent.ACTION_POINTER_UP -> {
                    lifecycle.coroutineScope.launch {
                        val simulationId = viewModel.selectedSimulation.value?.id ?: return@launch
                        controller.applyInputBuffer(simulationId)
                    }
                }

                else -> putCells(screenX, screenY)
            }
            return true
        }

        when (event.actionMasked) {
            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL,
            MotionEvent.ACTION_POINTER_UP -> {
                lifecycle.coroutineScope.launch {
                    val simulationId = viewModel.selectedSimulation.value?.id ?: return@launch
                    controller.applyInputBuffer(simulationId)
                }
                draggedSimulationId = null
            }
        }

        if (draggedSimulationId != null) {
            move(draggedSimulationId!!, screenX, screenY)
        }

        scaleGestureDetector.onTouchEvent(event)
        gestureDetector.onTouchEvent(event)

        return true
    }

    private fun move(id: Long, screenX: Float, screenY: Float) {
        lifecycle.coroutineScope.launch {
            controller.screenToWorld(screenX, screenY)?.let { (x, y) ->
                controller.moveSpatialGrid(id, x.toInt(), y.toInt())
            }
        }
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

    private fun updateChartData(data: List<Pair<Int, Color>>) = with(binding.simulationControlPanel.simulationDetailsStatisticsChart.barChart) {
        val labels = mutableListOf<String>()
        val colors = mutableListOf<Int>()
        val entries = mutableListOf<BarEntry>()
        data.filter { it.first != 0 }.forEachIndexed { index, value ->
            labels.add(index.toString())
            colors.add(value.second.toArgb())
            entries.add(BarEntry(entries.size.toFloat(), value.first.toFloat()))
        }

        xAxis.valueFormatter = IndexAxisValueFormatter(labels)

        setDataSet(entries, colors)
        animateY(1000)
        invalidate()
    }

    fun BarChart.setupChart() {
        this.setDrawBarShadow(false)
        this.setDrawValueAboveBar(true)

        this.description.isEnabled = false

        this.isHighlightPerTapEnabled = true
        this.isHighlightPerDragEnabled = false
        this.isHighlightFullBarEnabled = false

        this.setScaleEnabled(true)
        this.setDragEnabled(true)
        this.setPinchZoom(true)

        this.setDrawGridBackground(false)

        this.legend.isEnabled = false

        /*
        val offsetTop = resources.getDimension(R.dimen.)
        val offsetLeft = resources.getDimension(R.dimen.)
        val offsetRight = resources.getDimension(R.dimen.)
        val offsetBottom = resources.getDimension(R.dimen.)
        this.setExtraOffsets(offsetLeft, offsetTop, offsetRight, offsetBottom)
         */
        this.setExtraOffsets(10f, 10f, 10f, 10f)
        /*
        val roundedBarChartRenderer = RoundedBarChartRenderer(
            this, this.animator, this.viewPortHandler,
            resources.getDimension(R.dimen.material_card_view_corner_radius).toInt()
        )
        this.renderer = roundedBarChartRenderer

         */


    }

    fun BarChart.configChart() {
        val font = ResourcesCompat.getFont(context, R.font.jost_medium)
        val fontSize = 20f//context.getDimenInDp(R.dimen.fragment_statistics_chart_font_size)
        val fontColor = TypedValue()
        val gridLineWidth = 2f//resources.getDimension(R.dimen.fragment_chart_grid_line_width)
        val gridLineColor = TypedValue()

        context.theme.resolveAttribute(
            com.google.android.material.R.attr.colorSecondary,
            gridLineColor,
            true,
        )
        context.theme.resolveAttribute(
            com.google.android.material.R.attr.colorOnSurface,
            fontColor,
            true,
        )

        val xAxis: XAxis = this.xAxis
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM)
        xAxis.typeface = font
        xAxis.textSize = fontSize
        xAxis.setDrawGridLines(false)
        xAxis.granularity = 1f
        //xAxis.setLabelCount(5)
        //xAxis.valueFormatter
        xAxis.axisLineWidth = gridLineWidth
        xAxis.axisLineColor = gridLineColor.data
        xAxis.spaceMin = 1f
        xAxis.spaceMax = 1f
        xAxis.textColor = fontColor.data

        val leftAxis: YAxis = this.axisLeft
        leftAxis.typeface = font
        leftAxis.textSize = fontSize
        //leftAxis.valueFormatter = leftAxisFormatter
        leftAxis.setPosition(YAxis.YAxisLabelPosition.OUTSIDE_CHART)
        leftAxis.axisMinimum = 0f
        leftAxis.gridLineWidth = gridLineWidth
        leftAxis.axisLineWidth = gridLineWidth
        leftAxis.axisLineColor = gridLineColor.data
        leftAxis.gridColor = gridLineColor.data
        leftAxis.textColor = fontColor.data


        this.axisRight.isEnabled = false
    }


        fun BarChart.setDataSet(values: List<BarEntry>, colors: List<Int>) {
            val set = BarDataSet(values, null)
            set.setDrawIcons(false)
            set.colors = colors

            set.setDrawValues(false)
            //set.valueFormatter = BarDataValueFormatter()

            val borderColor = TypedValue()
            context.theme.resolveAttribute(
                com.google.android.material.R.attr.colorSecondary,
                borderColor,
                true,
            )
            set.barBorderColor = borderColor.data
            set.barBorderWidth = 0.1f//resources.getDimension()

            val dataSets = ArrayList<IBarDataSet>()
            dataSets.add(set)

            val data = BarData(dataSets)

            val font = ResourcesCompat.getFont(context, R.font.jost_regular)
            val fontSize = 10f//context.getDimenInDp(R.dimen.)
            data.setValueTypeface(font)
            data.setValueTextSize(fontSize)

            this.axisLeft.axisMaximum = data.yMax + (data.yMax * 0.15f)

            this.setData(data)
            this.data.notifyDataChanged()
            this.notifyDataSetChanged()
        }

}



