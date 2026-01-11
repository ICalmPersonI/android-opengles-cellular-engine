package com.calmperson.impl.local_storage.data_persister

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder


internal object DataPersister {

    internal fun persist(dir: File, name: String, buffer: ByteBuffer) {
        val file = File(dir, name)
        FileOutputStream(file).channel.use { channel ->
            while (buffer.hasRemaining()) {
                channel.write(buffer)
            }
        }
    }

    internal fun retrieve(file: File): ByteBuffer {
        val size = file.length().toInt()
        val buffer = ByteBuffer.allocate(size).order(ByteOrder.nativeOrder())
        FileInputStream(file).channel.use { channel ->
            while (buffer.hasRemaining()) {
                channel.read(buffer)
            }
        }
        buffer.flip()
        return buffer
    }

}