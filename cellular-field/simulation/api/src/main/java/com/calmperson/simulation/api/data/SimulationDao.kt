package com.calmperson.simulation.api.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SimulationDao {
    @Query("SELECT COUNT(*) FROM simulationentity")
    suspend fun getCount(): Int

    @Query("SELECT * FROM simulationentity")
    fun getAll(): Flow<List<SimulationEntity>>

    @Query("SELECT * FROM simulationentity WHERE id = :id")
    fun findById(id: Long): SimulationEntity?

    @Query("DELETE FROM simulationentity WHERE id = :id")
    fun deleteById(id: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(vararg entity: SimulationEntity)

    @Delete
    fun delete(entity: SimulationEntity)
}