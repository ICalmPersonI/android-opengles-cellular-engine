package com.calmperson.cellularautomaton.view.fragment.cellularfield

import com.calmperson.cellularfieldengine.graphics.CellularField
import android.content.Context
import android.os.Bundle
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import com.badlogic.gdx.backends.android.AndroidFragmentApplication
import com.badlogic.gdx.math.Vector3
import com.calmperson.cellularfieldengine.CellState
import dagger.android.support.AndroidSupportInjection
import javax.inject.Inject

class CellularFieldFragmentApplication : AndroidFragmentApplication() {

    companion object {
        private val TAG = this::class.simpleName
    }

    @Inject
    lateinit var factory: ViewModelProvider.Factory

    private lateinit var field: CellularField

    private val viewModel: CellularFieldFragmentViewModel by lazy {
        ViewModelProvider(requireParentFragment(), factory)[CellularFieldFragmentViewModel::class.java]
    }

    override fun onAttach(context: Context) {
        AndroidSupportInjection.inject(this)
        super.onAttach(context)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val config = CellularField.Config(CellularFieldFragmentViewModel.CHUNK_SIZE)
        field = CellularField(viewModel.repository, config)
        val view = initializeForView(field)
        initListeners(view)
        return view
    }

    private fun initListeners(view: View) {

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
                override fun onScroll(e1: MotionEvent?, e2: MotionEvent, dX: Float, dY: Float): Boolean {
                    moveCamera(dX, dY)
                    return true
                }
            }
        )

        view.setOnTouchListener(
            object : View.OnTouchListener {
                override fun onTouch(p0: View?, event: MotionEvent?): Boolean {
                    if (event == null) return false
                    when(viewModel.fieldMode) {
                        FiledMode.MOVE -> {
                            scaleListener.onTouchEvent(event)
                            scrollListener.onTouchEvent(event)
                        }
                        else -> {
                            addCell(event.x, event.y, viewModel.cellBrushSize)
                        }
                    }
                    return true
                }

            }
        )
    }

    fun moveCamera(deltaX: Float, deltaY: Float) {
        field.moveCamera(deltaX, deltaY)
    }

    fun setZoom(scaleFactor: Float) {
        field.setZoom(scaleFactor)
    }

    fun addCell(screenX: Float, screenY: Float, size: Int) {
        val worldCoords = field.camera.unproject(Vector3(screenX, screenY, 0f))
        val worldX = worldCoords.x
        val worldY = worldCoords.y

        val cellX = (worldX / field.cellSize).toInt()
        val cellY = (worldY / field.cellSize).toInt()

        //viewModel.repository.put(cellX, cellY, CellState(0, 0))

        val topLeft = Pair(cellY - size, cellX - size)
        val bottomRight = Pair(cellY + size, cellX + size)
        for (y in topLeft.first..bottomRight.first) {
            for (x in topLeft.second..bottomRight.second) {
                viewModel.repository.put(x, y, CellState(0, 0))
            }
        }
    }

}