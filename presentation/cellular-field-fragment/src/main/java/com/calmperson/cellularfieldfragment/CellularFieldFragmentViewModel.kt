package com.calmperson.cellularfieldfragment

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.api.gl.color.Color
import com.calmperson.layout.api.SimulationBounds
import com.calmperson.layout.api.SimulationBoundsManager
import com.calmperson.simulation.api.spatial_grid.InitialContent
import com.calmperson.simulation.api.rule.Rule
import com.calmperson.simulation.api.rule.RuleBuilder
import com.calmperson.simulation.api.simulation.SimulationManager
import com.calmperson.simulation.api.tile.TileSize
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.ceil

@HiltViewModel
class CellularFieldFragmentViewModel @Inject constructor(
    private val simulationBoundsManager: SimulationBoundsManager,
    private val simulationManager: SimulationManager,
    private val ruleBuilder: RuleBuilder
) : ViewModel() {

    companion object {
        private val TAG = CellularFieldFragmentViewModel::class.simpleName
        private const val DEFAULT_TILE_SIZE = 256
        private const val DEFAULT_SIMULATION_INPUT_BUFFER_CAPACITY = 10
    }

    private var tileSize = TileSize(DEFAULT_TILE_SIZE)

    var fieldMode: FieldMode = FieldMode.MOVE
    var cellBrushSize: Int = 0
    var cellBrushState: Byte = 1
    var selectedSimulationId: Long? = null
    
    suspend fun load_test_data() {
        /*
        val rule = ruleBuilder.withSelf().and(1).isEquals(
            arg = 1,
            thenBranch = ruleBuilder.countNeighbors().isIn(
                array = byteArrayOf(2, 3),
                thenBranch = ruleBuilder.returns(1),
                elseBranch = ruleBuilder.returns(0)
            ),
            elseBranch = ruleBuilder.withSelf().and(1).isEquals(
                arg = 0,
                thenBranch = ruleBuilder.countNeighbors().isEquals(
                    arg = 3,
                    thenBranch = ruleBuilder.returns(1),
                    elseBranch = ruleBuilder.returns(0)
                ),
                elseBranch = ruleBuilder.returns(0)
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

        val simulationFactory: suspend (Int, Int, Int, Int, Rule) -> (Long) = { x, y, w, h, rule ->
            val id = createSimulation(x, y, w, h, rule)
            val simulation = simulationManager.get(id)!!
            simulation.cellStateRegistry.fillWithRandomColors()
            //simulation.cellStateRegistry.edit(0, Color.BLACK)
            simulation.cellStateRegistry.edit(1, Color.WHITE)
            id
        }

        val id1 = simulationFactory(0, 0, 1000, 1000, rule)
        val simulation = simulationManager.get(id1)!!
        simulation.statisticBroadcast.subscribe {  genNumber, currGenDur, avgGenDur, stateCount ->
            Log.i(
                TAG,
                "Gen number: ${genNumber}, " +
                        "Curr gen duration: $currGenDur ms, " +
                        "Avg gen duration: $avgGenDur ms, " +
                        "Dead cells: ${stateCount.count { it != 0 }}"
            )
        }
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

    suspend fun createSimulation(x: Int, y: Int, width: Int, height: Int, rule: Rule): Long {
        val widthInTiles = ceil(width / tileSize.size.toDouble()).toInt()
        val heightInTiles = ceil(height / tileSize.size.toDouble()).toInt()

        val totalWidth = widthInTiles * tileSize.size
        val totalHeight = heightInTiles * tileSize.size
        val id = simulationManager.create(
            tileSize = tileSize,
            widthInTiles = widthInTiles, heightInTiles = heightInTiles,
            totalWidth = totalWidth, totalHeight = totalHeight,
            rule = rule,
            initialContent = InitialContent.RANDOM,
            inputBufferCapacity = DEFAULT_SIMULATION_INPUT_BUFFER_CAPACITY
        )

        val centerTileX: Int = x shr tileSize.log2
        val centerTileY: Int = y shr tileSize.log2

        simulationBoundsManager.create(
            id,
            centerTileX,
            centerTileY,
            widthInTiles,
            heightInTiles
        )

        return id
    }

    suspend fun moveSimulation(id: Long, x: Int, y: Int) {
        val tileX: Int = x shr tileSize.log2
        val tileY: Int = y shr tileSize.log2
        simulationBoundsManager.move(id, tileX, tileY)
    }

    suspend fun getSimulationBoundsAt(x: Int, y: Int): SimulationBounds? {
        val tileX: Int = x shr tileSize.log2
        val tileY: Int = y shr tileSize.log2
        return simulationBoundsManager.get(tileX, tileY)
    }

    suspend fun startSimulation(id: Long) {
        simulationManager.start(id, tileSize)
    }

    suspend fun isSimulationRunning(id: Long): Boolean {
        return simulationManager.isRunning(id)
    }

    suspend fun stopSimulation(id: Long) {
        simulationManager.stop(id)
    }

    suspend fun putCells(x: Int, y: Int) {
        val tileX: Int = x shr tileSize.log2
        val tileY: Int = y shr tileSize.log2
        val bounds = simulationBoundsManager.get(tileX, tileY)
        if (bounds == null) {
            Log.e(TAG, "No simulation found at x=$x, y=$y.")
            return
        }

        val normX = x - (bounds.minX shl tileSize.log2)
        val normY = y - (bounds.minY shl tileSize.log2)
        val result = simulationManager.putCells(
            bounds.id,
            normX, normY,
            cellBrushState, cellBrushSize
        )
        if (!result) {
            Log.e(TAG, "Unable to put cells at x=$x, y=$y.")
        }
    }

    suspend fun releaseInputBuffers() {
        simulationManager.releaseInputBuffers()
    }

    suspend fun updateCellStateCount(id: Long) {
        simulationManager.updateCellStateCount(id)
    }

    override fun onCleared() {
        viewModelScope.launch { simulationManager.dispose() }
        super.onCleared()
    }

}