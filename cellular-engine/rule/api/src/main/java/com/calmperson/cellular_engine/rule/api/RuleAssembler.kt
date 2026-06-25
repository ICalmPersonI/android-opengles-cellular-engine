package com.calmperson.cellular_engine.rule.api

interface RuleAssembler {

    fun set(rule: Rule?)
    fun setName(name: String)
    fun setRoot(type: RuleNodeType, value: List<UByte>, attachOldRootToLeft: Boolean)
    fun insertFront(targetId: Long, type: RuleNodeType, value: List<UByte>, attachExistingToLeft: Boolean)
    fun insertLeft(targetId: Long, type: RuleNodeType, value: List<UByte>, shiftExistingToLeft: Boolean)
    fun insertRight(targetId: Long, type: RuleNodeType, value: List<UByte>, shiftExistingToLeft: Boolean)
    fun replace(targetId: Long, type: RuleNodeType, value: List<UByte>, attachExistingToLeft: Boolean)
    fun remove(targetId: Long, keepLeftSubtree: Boolean)
    fun swapBranches(targetId: Long)
    fun assemble(): Rule

}