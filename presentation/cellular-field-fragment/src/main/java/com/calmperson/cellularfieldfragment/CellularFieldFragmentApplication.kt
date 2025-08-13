package com.calmperson.cellularfieldfragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.badlogic.gdx.backends.android.AndroidFragmentApplication
import com.calmperson.cellularengine.presentation.CellularField
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CellularFieldFragmentApplication : AndroidFragmentApplication() {

    companion object {
        private val TAG = this::class.simpleName
    }

    private lateinit var createNewSimulationDialogFragment: CreateNewSimulationDialogFragment
    private val viewModel: CellularFieldFragmentViewModel by viewModels(ownerProducer = { requireParentFragment() })
    private val field: CellularField by lazy {
        val config = CellularField.Config()
        CellularField(config, viewModel.simulationManager)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        createNewSimulationDialogFragment = CreateNewSimulationDialogFragment()
        return initializeForView(field).apply {
            initListeners(this)
        }
    }

    private fun initListeners(field: View) {

        val scaleListener = ScaleGestureDetector(
            requireContext(),
            object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                override fun onScale(detector: ScaleGestureDetector): Boolean {
                    setZoom(detector.scaleFactor)
                    return true

                }
            }
        )

        val scrollListener = GestureDetector(
            requireContext(),
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onScroll(
                    e1: MotionEvent?,
                    e2: MotionEvent,
                    dX: Float,
                    dY: Float
                ): Boolean {
                    moveCamera(dX, dY)
                    return true
                }
            }
        )

        field.setOnTouchListener(
            object : View.OnTouchListener {
                @SuppressLint("ClickableViewAccessibility")
                override fun onTouch(p0: View?, event: MotionEvent?): Boolean {
                    if (event == null) return false
                    when(viewModel.fieldMode) {
                        FieldMode.MOVE -> {
                            if (event.action == MotionEvent.ACTION_DOWN) {
                                openSimulationControlDialog(event.x, event.y)
                            }
                            scaleListener.onTouchEvent(event)
                            scrollListener.onTouchEvent(event)
                        }
                        FieldMode.DRAW -> {
                            addCells(event.x, event.y, viewModel.cellBrushSize)
                        }
                        FieldMode.CREATE_WINDOW -> {
                            if (event.action != MotionEvent.ACTION_DOWN) return false
                            createNewWindow(event.x, event.y)
                        }
                        else -> {
                            removeCells(event.x, event.y, viewModel.cellBrushSize)
                        }
                    }
                    return true
                }

            }
        )
    }

    fun openSimulationControlDialog(screenX: Float, screenY: Float) {
        field.onClick(screenX, screenY) { x, y ->
            if (viewModel.simulationManager.get(x.toInt(), y.toInt()) == null) return@onClick
            SimulationControlDialogFragment.newInstance(
                x.toInt(), y.toInt()
            ).show(parentFragmentManager, CreateNewSimulationDialogFragment.TAG)
        }
    }

    fun moveCamera(deltaX: Float, deltaY: Float) {
        field.moveCamera(deltaX, deltaY)
    }

    fun setZoom(scaleFactor: Float) {
        field.setZoom(scaleFactor)
    }

    fun createNewWindow(screenX: Float, screenY: Float) {
        field.onClick(screenX, screenY) { x, y ->
            CreateNewSimulationDialogFragment.newInstance(
                x.toInt(), y.toInt()
            ).show(parentFragmentManager, CreateNewSimulationDialogFragment.TAG)
        }
    }

    fun addCells(screenX: Float, screenY: Float, size: Int) {
        field.onClick(screenX, screenY) { x, y ->
            /*
            viewModel.addCells(
                start = x.toInt() + -size,
                top = y.toInt() + -size,
                end = x.toInt() + size,
                bottom = y.toInt() + size
            )

             */
        }
    }

    fun removeCells(screenX: Float, screenY: Float, size: Int) {
        field.onClick(screenX, screenY) { x, y ->
            /*
            viewModel.removeCells(
                start = x.toInt() + -size,
                top = y.toInt() + -size,
                end = x.toInt() + size,
                bottom = y.toInt() + size
            )

             */
        }
    }

    override fun exit() {

    }

}