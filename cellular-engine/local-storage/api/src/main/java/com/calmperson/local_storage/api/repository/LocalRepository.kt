package com.calmperson.local_storage.api.repository

import com.calmperson.local_storage.api.file.FileReader
import com.calmperson.local_storage.api.file.FileWriter
import com.calmperson.uint8_buffer.api.Uint8Buffer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.tinylog.kotlin.Logger
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.concurrent.ConcurrentHashMap

abstract class LocalRepository<T>(
    private val fileWriter: FileWriter,
    private val fileReader: FileReader
) {
    abstract val version: Int

    protected val storage = ConcurrentHashMap<Long, T & Any>()
    abstract fun put(obj: T)
    abstract fun get(id: Long): T?
    abstract fun remove(id: Long): T?
    abstract fun contains(id: Long): Boolean
    abstract  fun getAll(): List<T>
    abstract suspend fun save(id: Long, dir: File): Boolean
    abstract suspend fun load(id: Long, dir: File): Boolean

    protected suspend fun write(dir: File, fileName: String, byteArray: ByteArray, message: String): Boolean = try {
        withContext(Dispatchers.IO) {
            val file = File(dir, fileName)
            file.parentFile?.mkdirs()
            fileWriter.write(byteArray, file)
        }
    } catch (e: Exception) {
        Logger.warn { message + "\n" + e.stackTraceToString() }
        false
    }

    protected suspend fun writeUint8Buffer(dir: File, fileName: String, buffer: Uint8Buffer, message: String): Boolean = try {
        withContext(Dispatchers.IO) {
            val file = File(dir, fileName)
            file.parentFile?.mkdirs()
            fileWriter.write(buffer, file)
        }
    } catch (e: Exception) {
        Logger.warn { message + "\n" + e.stackTraceToString() }
        false
    }

    protected suspend fun read(dir: File, fileName: String, message: String): ByteArray? = try {
        withContext(Dispatchers.IO) {
            val file = File(dir, fileName)
            fileReader.read(file)
        }
    } catch (e: Exception) {
        Logger.warn { message + "\n" + e.stackTraceToString() }
        null
    }

    protected suspend fun readAsUint8Buffer(dir: File, fileName: String, message: String): Uint8Buffer? = try {
        withContext(Dispatchers.IO) {
            val file = File(dir, fileName)
            fileReader.readAsUint8Buffer(file)
        }
    } catch (e: Exception) {
        Logger.warn { message + "\n" + e.stackTraceToString() }
        null
    }

    protected fun rename(dir: File, temp: String, bin: String) {
        val source = File(dir, temp).toPath()
        val target = File(dir, bin).toPath()

        Files.createDirectories(target.parent)
        Files.move(
            source,
            target,
            StandardCopyOption.ATOMIC_MOVE,
            StandardCopyOption.REPLACE_EXISTING
        )
    }

}