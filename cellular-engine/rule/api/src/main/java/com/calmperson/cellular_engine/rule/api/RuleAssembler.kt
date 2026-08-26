package com.calmperson.cellular_engine.rule.api

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
interface RuleAssembler {

    fun set(rule: Rule?)
    fun setName(name: String)
    fun setRoot(nodeSpec: RuleNodeSpec, attachOldRootToLeft: Boolean)
    fun insertFront(targetId: Uuid, nodeSpec: RuleNodeSpec, attachExistingToLeft: Boolean)
    fun insertLeft(targetId: Uuid, nodeSpec: RuleNodeSpec, shiftExistingToLeft: Boolean)
    fun insertRight(targetId: Uuid, nodeSpec: RuleNodeSpec, shiftExistingToLeft: Boolean)
    fun replace(targetId: Uuid, nodeSpec: RuleNodeSpec, attachExistingToLeft: Boolean)
    fun remove(targetId: Uuid, keepLeftSubtree: Boolean)
    fun swapBranches(targetId: Uuid)
    fun getNodeType(targetId: Uuid): RuleNodeType
    fun getNodeExpression(targetId: Uuid): String
    fun getActionNodeOp(targetId: Uuid): ActionOp?
    fun getConstants(): Map<String, UByte>
    fun putConstant(name: String, value: UByte)
    fun removeConstant(name: String)
    fun assemble(): Rule

}