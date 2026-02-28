package com.calmperson.local_storage.impl

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.calmperson.local_storage.api.file.FileWriter
import com.calmperson.uint8_buffer.api.Uint8Buffer
import com.calmperson.uint8_buffer.impl.Uint8BufferImpl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.zip.CRC32
import kotlin.random.Random
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.fail

@RunWith(AndroidJUnit4::class)
internal class FileWriterTest {

    private lateinit var context: Context
    private lateinit var writer: FileWriter
    private lateinit var testDispatcher: TestDispatcher

    private lateinit var file: File

    private var uint8Buffer: Uint8Buffer? = null


    @OptIn(ExperimentalCoroutinesApi::class)
    @Before
    fun setUp() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        writer = FileWriterImpl()

        testDispatcher = UnconfinedTestDispatcher()
        Dispatchers.setMain(testDispatcher)

        file = File(context.filesDir, "test_native.bin")
    }

    private fun crc32Checksum(bytes: ByteArray): Int {
        val crc = CRC32()
        val sizeBytes = ByteBuffer.allocate(4).order(ByteOrder.nativeOrder()).putInt(bytes.size).array()
        crc.update(sizeBytes)
        crc.update(bytes)
        return crc.value.toInt()
    }

    private fun generateContent(size: Int): ByteArray {
        val content = ByteArray(size)
        Random.nextBytes(content)
        return content
    }

    /**
     *  File structure: `[4 bytes - checksum(content size + content)][4 bytes - content size][content]`
     */
    private fun assertFileContentSuccess(file: File, expectedContent: ByteArray, expectedChecksum: Int) {
        val bytes = file.readBytes()

        val actualChecksum = ByteBuffer.wrap(bytes.sliceArray(0 until 4))
            .order(ByteOrder.nativeOrder())
            .int
        assertEquals(expectedChecksum, actualChecksum, "Mismatch checksum.")
        
        val actualContentLength = ByteBuffer.wrap(bytes.sliceArray(4 until 8))
            .order(ByteOrder.nativeOrder())
            .int
        assertEquals(expectedContent.size, actualContentLength, "Mismatch content length.")
        
        val actualContent = bytes.sliceArray(8 until bytes.size)
        assertContentEquals(expectedContent, actualContent, "Mismatch content.")
    }

    @Test
    fun writeByteArray_EmptyData_Success() {
        val expectedContentLength = 0
        val expectedContent = generateContent(expectedContentLength)
        val expectedChecksum = crc32Checksum(expectedContent)

        runTest {
            assertTrue(writer.write(expectedContent, file), "Fail to write data.")
        }

        assertFileContentSuccess(file, expectedContent, expectedChecksum)
    }

    @Test
    fun writeUint8Buffer_EmptyData_Success() {
        val expectedContentLength = 0
        val expectedContent = generateContent(expectedContentLength)
        val expectedChecksum = crc32Checksum(expectedContent)

        uint8Buffer = Uint8BufferImpl(expectedContent)

        runTest {
            assertTrue(writer.write(uint8Buffer!!, file), "Fail to write data.")
        }

        assertFileContentSuccess(file, expectedContent, expectedChecksum)
    }

    @Test
    fun writeByteArray_RewriteFile_Success() {
        val expectedContentLength = 10
        val expectedContent = generateContent(expectedContentLength)
        val expectedChecksum = crc32Checksum(expectedContent)

        runTest {
            assertTrue(writer.write(expectedContent, file), "Fail to write data.")
        }

        assertFileContentSuccess(file, expectedContent, expectedChecksum)

        val rewrittenExpectedContentLength = 20
        val rewrittenExpectedContent = generateContent(rewrittenExpectedContentLength)
        val rewrittenExpectedChecksum = crc32Checksum(rewrittenExpectedContent)

        runTest {
            assertTrue(writer.write(rewrittenExpectedContent, file), "Fail to rewrite data.")
        }

        assertFileContentSuccess(file, rewrittenExpectedContent, rewrittenExpectedChecksum)
    }

    @Test
    fun writeUint8Buffer_RewriteFile_Success() {
        val expectedContentLength = 10
        val expectedContent = generateContent(expectedContentLength)
        val expectedChecksum = crc32Checksum(expectedContent)

        uint8Buffer = Uint8BufferImpl(expectedContent)

        runTest {
            assertTrue(writer.write(uint8Buffer!!, file), "Fail to write data.")
        }

        assertFileContentSuccess(file, expectedContent, expectedChecksum)
        uint8Buffer!!.destroy()

        val rewrittenExpectedContentLength = 20
        val rewrittenExpectedContent = generateContent(rewrittenExpectedContentLength)
        val rewrittenExpectedChecksum = crc32Checksum(rewrittenExpectedContent)

        uint8Buffer = Uint8BufferImpl(rewrittenExpectedContent)

        runTest {
            assertTrue(writer.write(uint8Buffer!!, file), "Fail to rewrite data.")
        }

        assertFileContentSuccess(file, rewrittenExpectedContent, rewrittenExpectedChecksum)
    }

    @Test
    fun writeByteArray_ContentLengthIs10_Success() {
        val expectedContentLength = 10
        val expectedContent = generateContent(expectedContentLength)
        val expectedChecksum = crc32Checksum(expectedContent)

        runTest {
            assertTrue(writer.write(expectedContent, file), "Fail to write data.")
        }

        assertFileContentSuccess(file, expectedContent, expectedChecksum)
    }

    @Test
    fun writeUint8Buffer_ContentLengthIs10_Success() {
        val expectedContentLength = 10
        val expectedContent = generateContent(expectedContentLength)
        val expectedChecksum = crc32Checksum(expectedContent)

        uint8Buffer = Uint8BufferImpl(expectedContent)

        runTest {
            assertTrue(writer.write(uint8Buffer!!, file), "Fail to write data.")
        }

        assertFileContentSuccess(file, expectedContent, expectedChecksum)
    }

    @Test
    fun writeByteArray_ContentLengthIs50PercentOfAllowed_Success() {
        val expectedContentLength = writer.getMaxAllowedSize() / 2
        val expectedContent = generateContent(expectedContentLength)
        val expectedChecksum = crc32Checksum(expectedContent)

        runTest {
            assertTrue(writer.write(expectedContent, file), "Fail to write data.")
        }

        assertFileContentSuccess(file, expectedContent, expectedChecksum)
    }

    @Test
    fun writeUint8Buffer_ContentLengthIs50PercentOfAllowed_Success() {
        val expectedContentLength = writer.getMaxAllowedSize() / 2
        val expectedContent = generateContent(expectedContentLength)
        val expectedChecksum = crc32Checksum(expectedContent)

        uint8Buffer = Uint8BufferImpl(expectedContent)

        runTest {
            assertTrue(writer.write(uint8Buffer!!, file), "Fail to write data.")
        }

        assertFileContentSuccess(file, expectedContent, expectedChecksum)
    }

    @Test
    fun writeByteArray_ContentLengthExceedsAllowed_Fails() {
        val content = generateContent(writer.getMaxAllowedSize() + 1)

        runTest {
            assertFalse(
                writer.write(content, file),
                "Content length is greater than MAX_ALLOWED_SIZE(${writer.getMaxAllowedSize()} bytes) should not been written."
            )
        }
    }

    @Test
    fun writeUint8Buffer_ContentLengthExceedsAllowed_Fails() {
        val content = generateContent(writer.getMaxAllowedSize() + 1)
        uint8Buffer = Uint8BufferImpl(content)

        runTest {
            assertFalse(
                writer.write(uint8Buffer!!, file),
                "Content length is greater than MAX_ALLOWED_SIZE(${writer.getMaxAllowedSize()} bytes) should not been written."
            )
        }
    }

    @Test
    fun writeByteArray_UnexistedFile_CreatesFile() {
        val content = byteArrayOf(1, 2, 3, 4)

        runTest {
            assertTrue(writer.write(content, file), "File should be created.")
        }
    }

    @Test
    fun writeUint8Buffer_UnexistedFile_CreatesFile() {
        val content = byteArrayOf(1, 2, 3, 4)
        uint8Buffer = Uint8BufferImpl(content)

        runTest {
            assertTrue(writer.write(uint8Buffer!!, file), "File should be created.")
        }
    }

    @Test
    fun writeByteArray_InvalidDirectory_Fails() {
        val file = File("invalid/dir", "test_native.bin")

        runTest {
            assertFalse(writer.write(byteArrayOf(), file), "File should not be created.")
        }
    }

    @Test
    fun writeUint8Buffer_InvalidDirectory_Fails() {
        val file = File("invalid/dir", "test_native.bin")
        uint8Buffer = Uint8BufferImpl(byteArrayOf())

        runTest {
            assertFalse(writer.write(uint8Buffer!!, file), "File should not be created.")
        }
    }

    @Test
    fun writeUint8Buffer_DestroyedUint8Buffer_ThrowsException() {
        val buffer = Uint8BufferImpl(byteArrayOf())
        buffer.destroy()

        runTest {
            try {
                writer.write(buffer, file)
                fail("Destroyed uint8buffer can't be written.")
            } catch (_: IllegalStateException) { }
        }
    }

    @Test
    fun writeUint8Buffer_DisposedUint8Buffer_ThrowsException() {
        val buffer = Uint8BufferImpl(byteArrayOf())
        buffer.dispose()

        runTest {
            try {
                writer.write(buffer, file)
                fail("Disposed uint8buffer can't be written.")
            } catch (_: IllegalStateException) { }
        }
    }

    @Test
    fun writeUint8Buffer_InvalidUint8Buffer_ThrowsException() {
        val buffer = object : Uint8Buffer {
            override fun toByteArray(): ByteArray = byteArrayOf()
            override fun destroy() {}
            override fun dispose() {}
        }

        runTest {
            try {
                writer.write(buffer, file)
                fail("Only Uint8BufferImpl can be written.")
            } catch (_: IllegalStateException) { }
        }
    }

    @Test
    fun getMaxAllowedSize_Success() {
        val expected = 8192 * 8192
        assertEquals(expected, writer.getMaxAllowedSize())
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @After
    fun cleanup() {
        context.filesDir.deleteRecursively()
        uint8Buffer?.destroy()
        Dispatchers.resetMain()
    }

}