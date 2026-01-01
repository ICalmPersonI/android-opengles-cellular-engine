package com.calmperson.cellularfieldfragment

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.api.cellstate.Color
import com.calmperson.api.scene.SimulationBoundsManager
import com.calmperson.api.simulation.SimulationManager
import com.calmperson.rule.RuleBuilderImpl.Companion.countNeighbors
import com.calmperson.rule.RuleBuilderImpl.Companion.withSelf
import com.calmperson.rule.RuleBuilderImpl.Companion.returns
import com.calmperson.rule.api.Rule
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
public class CellularFieldFragmentViewModel @Inject constructor(
    public val simulationBoundsManager: SimulationBoundsManager,
    public val simulationManager: SimulationManager,
) : ViewModel() {

    public companion object {
        private val TAG = CellularFieldFragmentViewModel::class.simpleName
    }

    public var fieldMode: FieldMode = FieldMode.MOVE
    public var cellBrushSize: Int = 0
    public var cellBrushState: Byte = 1
    public var selectedSimulationId: UUID? = null

    private val _isRunning: MutableStateFlow<Boolean> = MutableStateFlow(false)

    public val isRunning: StateFlow<Boolean>
        get() = _isRunning

    init {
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
        /*
        val rule = countNeighbors().plusSelf().isIn(
            array = byteArrayOf(0, 1, 2, 3, 5),
            thenBranch = withSelf().shl(1).or(0),
            elseBranch = countNeighbors().plusSelf().isIn(
                array = byteArrayOf(4, 6, 7, 8, 9),
                thenBranch = withSelf().shl(1).or(1),
                elseBranch = returns(1)
            )
        ).build() // Vote
         */

        val id = createSimulation(0, 0, 2000, 2000, rule)
        val simulation = simulationManager.get(id)!!
        simulation.cellStateRegistry.fillWithRandomColors()
        simulation.cellStateRegistry.edit(0, Color.BLACK)
        simulation.collectStatistics { genNumber, currGenDur, avgGenDur, stateCount ->
            Log.i(
                TAG,
                "Gen number: ${genNumber}, " +
                        "Curr gen duration: $currGenDur ms, " +
                        "Avg gen duration: $avgGenDur ms, " +
                        "Dead cells: ${stateCount.count { (it and 1) == 0 }}"
            )
        }
        /*
        createWindow(0, 0, 128, 128)
        createWindow(200, 200, 128, 128)
        createWindow(-200, -200, 128, 128)
        createWindow(200, -200, 128 * 2, 128 * 2)
        createWindow(400, 400, 128, 128)
        createWindow(1, 0, 128, 128)
        createWindow(1500, 1500, 1000, 1000)
        createWindow(1500, 1500, 1000, 1000)
        createWindow(1500, 1500, 1128, 1128)
        createWindow(1500, 1500, 128 * 2, 128 * 2)
        createWindow(-1500, 1500, 700, 700)
        createWindow(-1128, 1128, 1128, 1128)
        createWindow(5, 0, 1128, 1128)
        createWindow(-1128, 0, 1128, 1128)
        createWindow(1, 1, 128 * 2, 128 * 2)
        createWindow(0, 0, 128, 128)


        simulationManager.connect(0, SimulationSocketSide.BOTTOM, 9, SimulationSocketSide.RIGHT)
        simulationManager.connect(0, SimulationSocketSide.LEFT, 5, SimulationSocketSide.TOP)
         */
    }

    public fun createSimulation(x: Int, y: Int, width: Int, height: Int, rule: Rule): UUID {
        val id = simulationManager.create(width, height, rule, viewModelScope)
        simulationBoundsManager.create(id, x, y, width, height)
        return id
    }

    public fun putCells(centerX: Int, centerY: Int) {
        val bounds = simulationBoundsManager.get(centerX, centerY)
        if (bounds == null) {
            Log.e(TAG, "No simulation found at x=$centerX, y=$centerY.")
            return
        }

        val result =
            simulationManager.putCells(bounds, centerX, centerY, cellBrushState, cellBrushSize)
        if (!result) {
            Log.e(TAG, "Unable to put cells at x=$centerX, y=$centerY.")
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