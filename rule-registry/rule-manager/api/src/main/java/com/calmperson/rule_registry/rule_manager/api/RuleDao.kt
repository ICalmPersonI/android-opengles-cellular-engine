package com.calmperson.rule_registry.rule_manager.api

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RuleDao {

    @Query("SELECT COUNT(*) FROM ruleentity")
    suspend fun getCount(): Int

    @Query("SELECT * FROM ruleentity")
    fun getAll(): Flow<List<RuleEntity>>

    @Query("SELECT * FROM ruleentity WHERE uuid = :uuid")
    fun findById(uuid: String): RuleEntity?

    @Query("SELECT * FROM ruleentity WHERE name = :name")
    fun findByName(name: String): RuleEntity?

    @Query("DELETE FROM ruleentity WHERE uuid = :uuid")
    fun deleteById(uuid: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(vararg entity: RuleEntity)

    @Delete
    fun delete(entity: RuleEntity)

}