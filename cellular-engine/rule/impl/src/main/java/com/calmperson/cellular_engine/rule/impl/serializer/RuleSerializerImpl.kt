package com.calmperson.cellular_engine.rule.impl.serializer

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleSerializer
import com.calmperson.cellular_engine.rule.impl.RuleCompiler
import com.calmperson.cellular_engine.rule.impl.RuleImpl
import com.calmperson.cellular_engine.rule.impl.cell_state_color_table.CellStateColorTableImpl
import kotlinx.serialization.json.Json
import java.nio.ByteBuffer
import kotlin.uuid.ExperimentalUuidApi

@OptIn(ExperimentalUuidApi::class)
internal class RuleSerializerImpl(
    private val ruleCompiler: RuleCompiler
) : RuleSerializer {

    override fun serialize(rule: Rule): String {
        if (rule !is RuleImpl) throw IllegalStateException()
        val entity = RuleEntity(
            id = rule.id,
            name = rule.name,
            tree = rule.tree,
            constants = rule.constants,
            argbColors = rule.cellStateColorTable.getAsArgb().toIntArray().toByteArray()
        )
        return Json.encodeToString(entity)
    }

    override fun deserialize(string: String): Rule {
        val entity = Json.decodeFromString<RuleEntity>(string)
        return ruleCompiler.compile(
            id = entity.id,
            name = entity.name,
            tree = entity.tree,
            constants = entity.constants,
            cellStateColorTable = CellStateColorTableImpl(
                colors = entity.argbColors.toIntArray().toList(),
                argb = true
            )
        )
    }

    private fun IntArray.toByteArray(): ByteArray {
        val buffer = ByteBuffer.allocate(this.size * 4)
        buffer.asIntBuffer().put(this)
        return buffer.array()
    }

    private fun ByteArray.toIntArray(): IntArray {
        val buffer = ByteBuffer.wrap(this)
        val intArray = IntArray(this.size / 4)
        buffer.asIntBuffer().get(intArray)
        return intArray
    }

}