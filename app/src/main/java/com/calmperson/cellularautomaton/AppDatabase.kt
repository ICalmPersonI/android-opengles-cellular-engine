package com.calmperson.cellularautomaton

import androidx.room.Database
import androidx.room.RoomDatabase
import com.calmperson.rule_registry.rule_manager.api.RuleEntity
import com.calmperson.rule_registry.rule_manager.api.RuleDao
import com.calmperson.simulation.api.data.SimulationEntity
import com.calmperson.simulation.api.data.SimulationDao

@Database(entities = [SimulationEntity::class, RuleEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun simulationDao(): SimulationDao
    abstract fun ruleDao(): RuleDao
}