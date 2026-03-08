package com.calmperson.local_storage.api.file

import com.calmperson.uint8_buffer.api.Uint8Buffer
import java.io.File

interface FileReader {

    fun read(file: File): ByteArray?
    fun readAsUint8Buffer(file: File): Uint8Buffer?
    fun getMaxAllowedSize(): Int
}