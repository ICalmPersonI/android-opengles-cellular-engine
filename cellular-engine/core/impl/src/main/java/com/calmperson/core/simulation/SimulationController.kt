package com.calmperson.core.simulation


import com.calmperson.api.Constants.CELL_STATES_NUMBER
import com.calmperson.api.spatial_grid.MutableSpatialGrid
import com.calmperson.api.spatial_grid.SpatialGrid
import com.calmperson.api.spatial_grid.SpatialGridProcessor
import com.calmperson.api.SpatialGridProcessorFactory
import com.calmperson.api.render.open_gl.Gl3
import com.calmperson.core.spatial_grid.SpatialGridTripleBuffer
import com.calmperson.rule.api.Rule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.system.measureTimeMillis

public class SimulationController(
    private val simulationId: UUID,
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

    private val spatialGridProcessor: SpatialGridProcessor by lazy {
        val initLatch = CountDownLatch(1)

        val executor = Executors.newSingleThreadExecutor { Thread(it, "Simulation №$simulationId Thread.") }
        val dispatcher = executor.asCoroutineDispatcher()
        val job = SupervisorJob()
        val scope = CoroutineScope(dispatcher + job)
        var processor: SpatialGridProcessor? = null
        scope.launch {
            processor = spatialGridProcessorFactory.create(scope, dispatcher, executor, job)
            initLatch.countDown()
        }
        initLatch.await()

        return@lazy processor!!
    }

    private var job: Job? = null
    private var delayDuration: Long = BASE_DELAY_DURATION

    private val _isRunning: AtomicBoolean = AtomicBoolean()
    public val isRunning: Boolean
        get() = _isRunning.get()

    public fun start() {
        if (_isRunning.get()) return
        _isRunning.set(true)
        job = spatialGridProcessor.scope.launch {

            while (_isRunning.get()) {
                Gl3.checkCurrentContext()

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
        spatialGridProcessor.destroy()
    }

    private fun gen() {
        val read: SpatialGrid = tripleBuffer.getCurrentReadBuffer()
        val back: MutableSpatialGrid = tripleBuffer.back

        spatialGridProcessor.process(
            read.handle, back.handle,
            stateCountBuffer,
            rule,
        )
    }

}
