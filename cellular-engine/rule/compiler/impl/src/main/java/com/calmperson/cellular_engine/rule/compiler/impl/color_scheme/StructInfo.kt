package com.calmperson.cellular_engine.rule.compiler.impl.color_scheme

data class StructInfo(
    val fields: List<FieldInfo>
) {
    data class FieldInfo(
        val name: String,
        val bits: Int
    )
}
