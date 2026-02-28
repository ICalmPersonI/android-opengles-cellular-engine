package com.calmperson.local_storage.impl

import com.calmperson.local_storage.api.file.FileWriter
import com.calmperson.uint8_buffer.api.Uint8Buffer
import com.calmperson.uint8_buffer.impl.Uint8BufferImpl
import java.io.File

class FileWriterImpl : FileWriter {

    companion object {
        init {
            System.loadLibrary("local_storage")
        }
    }

    override suspend fun write(data: ByteArray, file: File): Boolean {
        return write(file.absolutePath, data, data.size)
    }

    override suspend fun write(data: Uint8Buffer, file: File): Boolean {
        if (data !is Uint8BufferImpl) {
            throw IllegalStateException("Type mismatch. Required internal type: ${Uint8BufferImpl::class.simpleName}, actual: ${this::class.qualifiedName}")
        }
        return writeUint8Buffer(file.absolutePath, data.getHandle(), data.size)
    }

    external override fun getMaxAllowedSize(): Int
    private external fun write(fileName: String, src: ByteArray, size: Int): Boolean
    private external fun writeUint8Buffer(fileName: String, uint8BufferHandle: Long, size: Int): Boolean

}