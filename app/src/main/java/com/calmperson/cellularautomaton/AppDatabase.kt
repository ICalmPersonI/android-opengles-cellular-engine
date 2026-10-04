package com.calmperson.cellularautomaton

import androidx.room.Database
import androidx.room.RoomDatabase
import com.calmperson.rule_registry.rule_manager.api.RuleEntity
import com.calmperson.rule_registry.rule_manager.api.RuleDao

@Database(entities = [RuleEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun ruleDao(): RuleDao
}