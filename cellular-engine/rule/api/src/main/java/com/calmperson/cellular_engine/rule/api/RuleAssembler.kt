package com.calmperson.cellular_engine.rule.api

interface RuleAssembler {

    fun set(rule: Rule?)
    fun setName(name: String)
    fun setRoot(type: RuleNodeType, value: List<UByte>, attachOldRootToLeft: Boolean)
    fun insertFront(targetId: Int, type: RuleNodeType, value: List<UByte>, attachExistingToLeft: Boolean)
    fun insertLeft(targetId: Int, type: RuleNodeType, value: List<UByte>, shiftExistingToLeft: Boolean)
    fun insertRight(targetId: Int, type: RuleNodeType, value: List<UByte>, shiftExistingToLeft: Boolean)
    fun replace(targetId: Int, type: RuleNodeType, value: List<UByte>, attachExistingToLeft: Boolean)
    fun remove(targetId: Int, keepLeftSubtree: Boolean)
    fun swapBranches(targetId: Int)
    fun assemble(): Rule

}