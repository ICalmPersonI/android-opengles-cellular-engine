package com.calmperson.rule_registry.rule_manager.api

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class RuleEntity(
    @PrimaryKey val uuid: String,
    val rule: String,
    val timestamp: Long
)