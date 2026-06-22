package com.calmperson.cellular_engine.rule.api

interface RuleAssembler {

    fun set(rule: Rule?)
    fun setRoot(type: RuleNodeType, value: List<UByte>): Boolean
    fun insertFront(targetId: Long, type: RuleNodeType, value: List<UByte>): Boolean
    fun insertLeft(targetId: Long, type: RuleNodeType, value: List<UByte>): Boolean
    fun insertRight(targetId: Long, type: RuleNodeType, value: List<UByte>): Boolean
    fun replace(targetId: Long, type: RuleNodeType, value: List<UByte>): Boolean
    fun remove(targetId: Long): Boolean
    fun assemble(name: String): Rule

}