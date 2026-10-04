package com.calmperson.cellular_engine.rule.api

object RuleStructPacker {

    fun Rule.Commited.packStruct(values: List<Int>): UByte {
        var packed = 0
        if (stateStruct.fields.size != values.size) throw IllegalStateException()

        var i = 0
        while (i < values.size) {
            val field = stateStruct.fields[i]
            val mask = field.mask
            val offset = field.offset

            packed = packed or ((values[i] and mask) shl offset)

            i++
        }

        if (packed > UByte.MAX_VALUE.toInt()) throw IllegalStateException()

        return packed.toUByte()
    }

}