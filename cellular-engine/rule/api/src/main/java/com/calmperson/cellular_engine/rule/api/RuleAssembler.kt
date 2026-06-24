package com.calmperson.cellular_engine.rule.api

interface RuleAssembler {

    fun set(rule: Rule?)
    fun setRoot(type: RuleNodeType, value: List<UByte>, attachOldRootToLeft: Boolean): Boolean
    fun insertFront(targetId: Long, type: RuleNodeType, value: List<UByte>, attachExistingToLeft: Boolean): Boolean
    fun insertLeft(targetId: Long, type: RuleNodeType, value: List<UByte>, shiftExistingToLeft: Boolean): Boolean
    fun insertRight(targetId: Long, type: RuleNodeType, value: List<UByte>, shiftExistingToLeft: Boolean): Boolean
    fun replace(targetId: Long, type: RuleNodeType, value: List<UByte>, attachExistingToLeft: Boolean): Boolean
    fun remove(targetId: Long, keepLeftSubtree: Boolean): Boolean
    fun assemble(name: String): Rule

}