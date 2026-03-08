package com.calmperson.local_storage.impl

import com.calmperson.local_storage.api.file.FileReader
import com.calmperson.uint8_buffer.impl.Uint8BufferImpl
import java.io.File

class FileReaderImpl : FileReader {

    companion object {
        init {
            System.loadLibrary("local_storage")
        }
    }

    override fun read(file: File): ByteArray? {
        val arr = read(file.absolutePath)
        return arr
    }

    override fun readAsUint8Buffer(file: File): Uint8BufferImpl? {
        val buffer = readAsUint8Buffer(file.absolutePath)
        return buffer
    }

    external override fun getMaxAllowedSize(): Int

    private external fun read(fileName: String): ByteArray?
    private external fun readAsUint8Buffer(fileName: String): Uint8BufferImpl?

}