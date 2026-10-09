package com.calmperson.cellular_field_fragment.di

import com.calmperson.cellular_engine.dependencies.CellularFieldRendererCreator
import com.calmperson.cellular_engine.dependencies.SpatialGridManagerCreator
import com.calmperson.cellular_field_fragment.CellularFieldGlSessionModule
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import com.calmperson.settings.settings_store.api.SettingsStoreRepository
import com.calmperson.simulation.api.state.SimulationStateStorage
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.api.tile.TileArray
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent
import dagger.hilt.android.scopes.ActivityScoped

@Module
@InstallIn(ActivityComponent::class)
class CellularFieldFragmentModule {

    @ActivityScoped
    @Provides
    fun provideCellularFieldGlSession(
        settingsStoreRepository: SettingsStoreRepository,
        simulationStateStorage: SimulationStateStorage,
        spatialGridManagerFactory: SpatialGridManagerCreator,
        cellularFieldRendererFactory: CellularFieldRendererCreator,
        ruleManager: RuleRepository
    ): CellularFieldGlSessionModule = CellularFieldGlSessionModule(
        spatialGridManagerFactory = spatialGridManagerFactory,
        cellularFieldRendererFactory = cellularFieldRendererFactory,
        simulationStateStorage = simulationStateStorage,
        ruleManager = ruleManager,
        spatialGridSize = run {
            val size = settingsStoreRepository.getSpatialGridSize()
            val tileSize = SpatialGridManager.TILE_SIZE
            val tileCount = size / tileSize
            TileArray(tileSize, tileCount)
        }
    )

}