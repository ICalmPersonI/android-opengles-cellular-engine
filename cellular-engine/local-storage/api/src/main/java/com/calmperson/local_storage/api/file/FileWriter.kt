package com.calmperson.local_storage.api.file

import com.calmperson.uint8_buffer.api.Uint8Buffer
import java.io.File

interface FileWriter {
    suspend fun write(data: ByteArray, file: File): Boolean
    suspend fun write(data: Uint8Buffer, file: File): Boolean
    fun getMaxAllowedSize(): Int
}