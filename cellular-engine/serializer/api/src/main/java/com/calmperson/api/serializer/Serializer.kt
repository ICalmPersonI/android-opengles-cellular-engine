package com.calmperson.api.serializer

import java.nio.ByteBuffer
fun interface Serializer<T> {
    fun serialize(obj: T): ByteBuffer
}