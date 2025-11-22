package com.calmperson.cellularfieldfragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import com.badlogic.gdx.backends.android.AndroidFragmentApplication
import com.calmperson.android_native_ops.ColorIndicesTextureBufferUpdaterJNI
import com.calmperson.render.CellularField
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
        CellularField(
            config,
            viewModel.simulationBoundsAABBTreeTripleBuffer,
            viewModel.simulationManager,
            ColorIndicesTextureBufferUpdaterJNI()
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        createNewSimulationDialogFragment = CreateNewSimulationDialogFragment()
        val config = AndroidApplicationConfiguration()
        config.useGL30 = true
        return initializeForView(field, config).apply {
            setOnTouchListener(
                CellularFieldOnTouchListener(
                    this@CellularFieldFragmentApplication,
                    viewModel, field, requireContext(),
                )
            )
        }
    }

    override fun exit() {

    }

}