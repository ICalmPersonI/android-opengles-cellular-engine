package com.calmperson.cellularfieldfragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration
import com.badlogic.gdx.backends.android.AndroidFragmentApplication
import com.calmperson.color_indices_texture_buffer_updater.ColorIndicesTextureBufferUpdater
import com.calmperson.render.CellularField
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject


@AndroidEntryPoint
public class CellularFieldFragmentApplication : AndroidFragmentApplication() {

    public companion object {
        private val TAG = this::class.simpleName
    }

    @Inject
    public lateinit var colorIndicesTextureBufferUpdater: ColorIndicesTextureBufferUpdater

    private lateinit var createNewSimulationDialogFragment: CreateNewSimulationDialogFragment
    private val viewModel: CellularFieldFragmentViewModel by viewModels(ownerProducer = { requireParentFragment() })
    private val field: CellularField by lazy {
        val config = CellularField.Config()
        CellularField(
            config,
            viewModel.simulationManager,
            viewModel.simulationBoundsManager,
            colorIndicesTextureBufferUpdater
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