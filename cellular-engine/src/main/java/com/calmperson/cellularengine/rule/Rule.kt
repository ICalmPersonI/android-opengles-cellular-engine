package com.calmperson.cellularengine.rule

import com.calmperson.cellularengine.adapter.CoordinateAdapter
import com.calmperson.cellularengine.contoller.UpdateController
import com.calmperson.cellularengine.data.spatialgrid.MutableSpatialGrid
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid
import it.unimi.dsi.fastutil.longs.LongOpenHashBigSet
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

public abstract class Rule(
    private val updateController: UpdateController,
    private val coroutineScope: CoroutineScope,
    bufferChunkSize: Int,
) : CoordinateAdapter() {

    public companion object {
        private const val BASE_DELAY_DURATION = 10L
    }

    private var job: Job? = null

    private val _isRunning = AtomicBoolean()
    private var delayDuration = BASE_DELAY_DURATION

    protected val nextGenBuffer: MutableSpatialGrid = MutableSpatialGrid(bufferChunkSize)
    protected val candidatesBuffer: LongOpenHashBigSet = LongOpenHashBigSet()

    public val isRunning: Boolean
        get() = _isRunning.get()


    protected abstract fun step(cells: SpatialGrid, keys: LongArray, start: Int, end: Int)

    public fun start() {
        if (_isRunning.get()) return
        _isRunning.set(true)
        job = coroutineScope.launch(Dispatchers.Default) {
            while (_isRunning.get()) {
                nextGenBuffer.clear()
                candidatesBuffer.clear()
                val currentGen = updateController.getCurrent()
                step(currentGen, currentGen.chunkKeys, 0, currentGen.chunkKeys.size)
                update()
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

    public fun update() {
        updateController.update(nextGenBuffer)
        nextGenBuffer.clear()
        candidatesBuffer.clear()
    }

}