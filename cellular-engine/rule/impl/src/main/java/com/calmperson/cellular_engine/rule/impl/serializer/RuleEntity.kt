package com.calmperson.cellular_engine.rule.impl.serializer

import com.calmperson.cellular_engine.rule.api.node.RuleNodeSpec
import kotlinx.serialization.Serializable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@Serializable
@OptIn(ExperimentalUuidApi::class)
internal data class RuleEntity(
    val id: Uuid,
    val name: String,
    val preorder: List<RuleNodeSpec?>,
    val constants: Map<String, UByte>,
    val argbColors: ByteArray,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as RuleEntity

        if (id != other.id) return false
        if (name != other.name) return false
        if (preorder != other.preorder) return false
        if (constants != other.constants) return false
        if (!argbColors.contentEquals(other.argbColors)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + name.hashCode()
        result = 31 * result + preorder.hashCode()
        result = 31 * result + constants.hashCode()
        result = 31 * result + argbColors.contentHashCode()
        return result
    }

}