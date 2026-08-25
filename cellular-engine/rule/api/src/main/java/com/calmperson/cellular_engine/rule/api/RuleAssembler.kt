package com.calmperson.cellular_engine.rule.api

interface RuleAssembler {

    fun set(rule: Rule?)
    fun setName(name: String)
    fun setRoot(nodeSpec: RuleNodeSpec, attachOldRootToLeft: Boolean)
    fun insertFront(targetId: Int, nodeSpec: RuleNodeSpec, attachExistingToLeft: Boolean)
    fun insertLeft(targetId: Int, nodeSpec: RuleNodeSpec, shiftExistingToLeft: Boolean)
    fun insertRight(targetId: Int, nodeSpec: RuleNodeSpec, shiftExistingToLeft: Boolean)
    fun replace(targetId: Int, nodeSpec: RuleNodeSpec, attachExistingToLeft: Boolean)
    fun remove(targetId: Int, keepLeftSubtree: Boolean)
    fun swapBranches(targetId: Int)
    fun getNodeType(targetId: Int): RuleNodeType
    fun getNodeExpression(targetId: Int): String
    fun getActionNodeOp(targetId: Int): ActionOp?
    fun getConstants(): Map<String, UByte>
    fun putConstant(name: String, value: UByte)
    fun removeConstant(name: String)
    fun assemble(): Rule

}