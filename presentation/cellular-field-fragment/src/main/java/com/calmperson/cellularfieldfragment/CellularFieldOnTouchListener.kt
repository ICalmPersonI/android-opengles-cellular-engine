package com.calmperson.cellularfieldfragment

import android.content.Context
import android.util.Log
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.coroutineScope
import com.calmperson.render.api.RenderThread
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CellularFieldOnTouchListener(
    private val fragment: Fragment,
    private val renderThread: RenderThread,
    private val viewModel: CellularFieldFragmentViewModel,
    context: Context
) : View.OnTouchListener {

    companion object {
        private val TAG = CellularFieldOnTouchListener::class.simpleName
    }

    val scaleGestureDetector: ScaleGestureDetector = ScaleGestureDetector(
        context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                val scale = detector.scaleFactor
                fragment.lifecycle.coroutineScope.launch {
                    renderThread.zoom(scale)
                }
                return true
            }
        }
    )

    val gestureDetector: GestureDetector = GestureDetector(
        context, object : GestureDetector.SimpleOnGestureListener() {
            override fun onScroll(e1: MotionEvent?, e2: MotionEvent, dX: Float, dY: Float): Boolean {
                fragment.lifecycle.coroutineScope.launch {
                    renderThread.move(dX, dY)
                }
                return true
            }

            override fun onLongPress(e: MotionEvent) {
                openSimulationControlOrCreateSimulationDialog(e.x, e.y)
            }
        }
    )

    override fun onTouch(view: View?, event: MotionEvent?): Boolean {
        if (event == null) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL,
            MotionEvent.ACTION_POINTER_UP -> {
                viewModel.selectedSimulationId = null
                fragment.lifecycle.coroutineScope.launch {
                    viewModel.releaseInputBuffers()
                }
                return true
            }
        }
        val screenX = event.x
        val screenY = event.y
        when (viewModel.fieldMode) {
            FieldMode.MOVE -> {
                viewModel.selectedSimulationId?.let {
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

    fun move(id: Long, screenX: Float, screenY: Float) {
        fragment.lifecycle.coroutineScope.launch {
            val (x, y) = renderThread.screenToWorld(screenX, screenY)
            withContext(Dispatchers.Main) {
                viewModel.moveSimulation(id, x.toInt(), y.toInt())
            }
        }
    }

    fun openSimulationControlOrCreateSimulationDialog(screenX: Float, screenY: Float) {
        fragment.lifecycle.coroutineScope.launch {
            val (x, y) = renderThread.screenToWorld(screenX, screenY)
            withContext(Dispatchers.Main) {

                val simulation = viewModel.getSimulationAt(x.toInt(), y.toInt())


                if (simulation != null) {
                    //viewModel.selectedSimulationId = bounds.id


                    val simId = simulation.id
                    if (viewModel.isSimulationRunning(simId)) {
                        viewModel.stopSimulation(simId)
                    } else {
                        viewModel.startSimulation(simId)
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
    }

    private fun openSimulationControlDialog(worldX: Int, worldY: Int) {
        SimulationControlDialogFragment.newInstance(
            worldX, worldY
        ).show(fragment.parentFragmentManager, TAG)
    }

    private fun openCreateNewSimulationDialog(worldX: Int, worldY: Int) {
        CreateNewSimulationDialogFragment.newInstance(
            worldX, worldY
        ).show(fragment.parentFragmentManager, TAG)
    }

    private fun putCells(screenX: Float, screenY: Float) {
        fragment.lifecycle.coroutineScope.launch {
            if (renderThread.getZoom() > 1f) {
                withContext(Dispatchers.Main) {
                    Log.i(
                        CellularFieldOnTouchListener::class.simpleName,
                        "Drawing is not possible at a scale larger than 1:1.",
                    )
                }
                return@launch
            }

            val (worldX, worldY) = renderThread.screenToWorld(screenX, screenY)
            withContext(Dispatchers.Main) {
                viewModel.putCells(worldX.toInt(), worldY.toInt())
            }

        }
    }

}