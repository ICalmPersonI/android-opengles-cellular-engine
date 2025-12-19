package com.calmperson.core.simulation


import com.calmperson.api.Constants.CELL_STATES_NUMBER
import com.calmperson.core.spatialgrid.MutableSpatialGrid
import com.calmperson.core.spatialgrid.SpatialGrid
import com.calmperson.core.spatialgrid.SpatialGridTripleBuffer
import com.calmperson.rule.api.Rule
import com.calmperson.spatial_grid_processor.SpatialGridProcessor
import com.calmperson.spatial_grid_processor.SpatialGridProcessorFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExecutorCoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.system.measureTimeMillis

public class SimulationController(
    private val dispatcher: ExecutorCoroutineDispatcher,
    private val coroutineScope: CoroutineScope,
    private val tripleBuffer: SpatialGridTripleBuffer,
    private val spatialGridProcessorFactory: SpatialGridProcessorFactory,
    private val statisticsBroadcast: SimulationStatisticsBroadcast,
    private var rule: Rule
) {

    public companion object {
        private val TAG: String? = SimulationController::class.simpleName
        private const val BASE_DELAY_DURATION: Long = 10L
    }

    private val stateCountBuffer = ByteBuffer.allocateDirect(CELL_STATES_NUMBER * Int.SIZE_BYTES).order(ByteOrder.nativeOrder())

    private var spatialGridProcessor: SpatialGridProcessor? = null
    private var job: Job? = null
    private var delayDuration: Long = BASE_DELAY_DURATION

    private val _isRunning: AtomicBoolean = AtomicBoolean()
    public val isRunning: Boolean
        get() = _isRunning.get()

    public fun start() {
        if (_isRunning.get()) return
        _isRunning.set(true)
        job = coroutineScope.launch(dispatcher) {

            if (spatialGridProcessor == null) {
                spatialGridProcessor = spatialGridProcessorFactory.create()
            }

            while (_isRunning.get()) {
                tripleBuffer.back.clear()

                val duration = measureTimeMillis {
                    gen()
                }
                statisticsBroadcast.update(duration.toInt(), stateCountBuffer)

                tripleBuffer.update()
                delay(delayDuration)
            }
        }
    }

    public fun stop() {
        _isRunning.set(false)
        job?.cancel()
    }

    public fun scaleDelay(factor: Int) {
        delayDuration = BASE_DELAY_DURATION * factor
    }

    public fun dispose() {
        _isRunning.set(false)
        job?.cancel()
        spatialGridProcessor?.destroy()
    }

    private fun gen() {
        val readBuffer: SpatialGrid = tripleBuffer.getCurrentReadBuffer()
        val backBuffer: MutableSpatialGrid = tripleBuffer.back

        val widthInChunks = readBuffer.getWidthInChunks()
        val heightInChunks = readBuffer.getHeightInChunks()

        val read = readBuffer.chunksBuffer
        val readIsStable = readBuffer.isStableBuffer

        val back = backBuffer.chunksBuffer
        val backIsDirty = backBuffer.isDirtyBuffer

        spatialGridProcessor?.process(
            read, readIsStable, back, backIsDirty, stateCountBuffer,
            widthInChunks, heightInChunks,
            rule,
        )
    }

}
