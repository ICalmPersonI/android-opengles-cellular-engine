package com.calmperson.api.serializer

import java.nio.ByteBuffer

fun interface Deserializer<T> {
    fun deserialize(buffer: ByteBuffer): T?
}