package com.calmperson.cellularfieldfragment

import android.util.Log
import androidx.lifecycle.ViewModel
import com.calmperson.api.gl.color.Color
import com.calmperson.layout.api.SimulationBounds
import com.calmperson.layout.api.SimulationBoundsManager
import com.calmperson.simulation.api.grid.InitialContent
import com.calmperson.simulation.api.rule.Rule
import com.calmperson.simulation.api.rule.RuleBuilder
import com.calmperson.simulation.api.simulation.SimulationManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID
import javax.inject.Inject
import kotlin.math.ceil

@HiltViewModel
public class CellularFieldFragmentViewModel @Inject constructor(
    private val simulationBoundsManager: SimulationBoundsManager,
    private val simulationManager: SimulationManager,
    private val ruleBuilder: RuleBuilder
) : ViewModel() {

    public companion object {
        private val TAG = CellularFieldFragmentViewModel::class.simpleName
        private const val CHUNK_SIZE: Int = 256
        private const val CHUNK_SIZE_LOG2: Int = 8
    }

    public var fieldMode: FieldMode = FieldMode.MOVE
    public var cellBrushSize: Int = 0
    public var cellBrushState: Byte = 1
    public var selectedSimulationId: UUID? = null

    private val _isRunning: MutableStateFlow<Boolean> = MutableStateFlow(false)

    public val isRunning: StateFlow<Boolean>
        get() = _isRunning

    public fun load_test_data() {
        /*
        val rule = withSelf().and(1).isEquals(
            arg = 1,
            thenBranch = countNeighbors().isIn(
                array = byteArrayOf(2, 3),
                thenBranch = returns(1),
                elseBranch = returns(0)
            ),
            elseBranch = withSelf().and(1).isEquals(
                arg = 0,
                thenBranch = countNeighbors().isEquals(
                    arg = 3,
                    thenBranch = returns(1),
                    elseBranch = returns(0)
                ),
                elseBranch = returns(0)
            )
        ).build() // Game of Life
         */

        val rule = ruleBuilder.countNeighbors().plusSelf().isIn(
            array = byteArrayOf(0, 1, 2, 3, 5),
            thenBranch = ruleBuilder.withSelf().shl(1).or(0),
            elseBranch = ruleBuilder.countNeighbors().plusSelf().isIn(
                array = byteArrayOf(4, 6, 7, 8, 9),
                thenBranch = ruleBuilder.withSelf().shl(1).or(1),
                elseBranch = ruleBuilder.returns(1)
            )
        ).build() // Vote

        val simulationFactory: (Int, Int, Int, Int, Rule) -> (UUID) = { x, y, w, h, rule ->
            val id = createSimulation(x, y, w, h, rule)
            val simulation = simulationManager.get(id)!!
            simulation.cellStateRegistry.fillWithRandomColors()
            simulation.cellStateRegistry.edit(0, Color.BLACK)
            simulation.cellStateRegistry.edit(1, Color.WHITE)
            id
        }

        val id1 = simulationFactory(0, 0, 2000, 2000, rule)
        /*
        val simulation = simulationManager.get(id1)!!
        simulation.collectStatistics { genNumber, currGenDur, avgGenDur, stateCount ->
            Log.i(
                TAG,
                "Gen number: ${genNumber}, " +
                        "Curr gen duration: $currGenDur ms, " +
                        "Avg gen duration: $avgGenDur ms, " +
                        "Dead cells: ${stateCount.count { (it and 1) == 0 }}"
            )
        }

         */
        /*
        val id2 = simulationFactory(0, 0, 2046, 2046, rule)
        val id3 = simulationFactory(200, 200, 2046, 2046, rule)
        val id4 = simulationFactory(200, 200, 2046, 2046, rule)
        val id5 = simulationFactory(200, 200, 2046, 2046, rule)
        val id7 = simulationFactory(200, 200, 2046, 2046, rule)
        val id8 = simulationFactory(200, 200, 2046, 2046, rule)

         */


        /*
        val id2 = simulationFactory(0, 0, 128, 128, rule)
        val id3 = simulationFactory(200, 200, 128, 128, rule)
        val id4 = simulationFactory(-200, -200, 128, 128, rule)
        val id5 = simulationFactory(200, -200, 128 * 2, 128 * 2, rule)
        val id6 = simulationFactory(400, 400, 128, 128, rule)
        val id7 = simulationFactory(1, 0, 128, 128, rule)
        val id8 = simulationFactory(1500, 1500, 1000, 1000, rule)
        val id9 = simulationFactory(1500, 1500, 1000, 1000, rule)
        val id10 = simulationFactory(1500, 1500, 1128, 1128, rule)
        val id11 = simulationFactory(1500, 1500, 128 * 2, 128 * 2, rule)
        val id12 = simulationFactory(-1500, 1500, 700, 700, rule)
        val id13 = simulationFactory(-1128, 1128, 1128, 1128, rule)
        val id14 = simulationFactory(5, 0, 1128, 1128, rule)
        val id15 = simulationFactory(-1128, 0, 1128, 1128, rule)
        val id16 = simulationFactory(1, 1, 128 * 2, 128 * 2, rule)
        val id17 = simulationFactory(0, 0, 128, 128, rule)

         */
    }

    public fun createSimulation(x: Int, y: Int, width: Int, height: Int, rule: Rule): UUID {
        val widthInChunks = ceil(width / CHUNK_SIZE.toDouble()).toInt()
        val heightInChunks = ceil(height / CHUNK_SIZE.toDouble()).toInt()

        val realWidth = widthInChunks * CHUNK_SIZE
        val realHeight = heightInChunks * CHUNK_SIZE
        val id = simulationManager.create(realWidth, realHeight, rule, InitialContent.RANDOM)

        val centerChunkX: Int = x shr CHUNK_SIZE_LOG2
        val centerChunkY: Int = y shr CHUNK_SIZE_LOG2
        simulationBoundsManager.create(id, centerChunkX, centerChunkY, widthInChunks, heightInChunks)

        return id
    }

    public fun moveSimulation(id: UUID, x: Int, y: Int) {
        val chunkX: Int = x shr CHUNK_SIZE_LOG2
        val chunkY: Int = y shr CHUNK_SIZE_LOG2
        simulationBoundsManager.move(id, chunkX, chunkY)
    }

    public fun getSimulationBoundsAt(x: Int, y: Int): SimulationBounds? {
        val chunkX: Int = x shr CHUNK_SIZE_LOG2
        val chunkY: Int = y shr CHUNK_SIZE_LOG2
        return simulationBoundsManager.get(chunkX, chunkY)
    }

    public suspend fun startSimulation(id: UUID) {
        simulationManager.start(id)
    }

    public suspend fun isSimulationRunning(id: UUID): Boolean {
        return simulationManager.isRunning(id)
    }

    public suspend fun stopSimulation(id: UUID) {
        simulationManager.stop(id)
    }

    public fun putCells(x: Int, y: Int) {
        val chunkX: Int = x shr CHUNK_SIZE_LOG2
        val chunkY: Int = y shr CHUNK_SIZE_LOG2
        val bounds = simulationBoundsManager.get(chunkX, chunkY)
        if (bounds == null) {
            Log.e(TAG, "No simulation found at x=$x, y=$y.")
            return
        }

        val normX = x - (bounds.left shl CHUNK_SIZE_LOG2)
        val normY = y - (bounds.bottom shl CHUNK_SIZE_LOG2)
        val result = simulationManager.putCells(
            bounds.simulationId,
            normX, normY,
            cellBrushState, cellBrushSize
        )
        if (!result) {
            Log.e(TAG, "Unable to put cells at x=$x, y=$y.")
        }
    }

    public fun releaseInputBuffers() {
        simulationManager.releaseInputBuffers()
    }

    override fun onCleared() {
        simulationManager.dispose()
        super.onCleared()
    }

}