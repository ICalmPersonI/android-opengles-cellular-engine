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
import kotlin.random.Random
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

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
    private fun generateTestData(size: Int): ByteArray {
        val byteArray = ByteArray(size)
        Random.nextBytes(byteArray)
        return byteArray
    }

    private fun assertFileContentSuccess(file: File, expectedData: ByteArray) {
        // File structure: [4 bytes - data size][data]
        // The first 4 bytes contain the length of the data (uint32), so we skip them
        val fileBytes = file.readBytes()
        val actualHeader = ByteBuffer.wrap(fileBytes.sliceArray(0 until 4))
            .order(ByteOrder.nativeOrder())
            .int
        assertEquals(expectedData.size, actualHeader)
        val actualContent = fileBytes.sliceArray(4 until fileBytes.size)
        assertContentEquals(expectedData, actualContent)
    }

    @Test
    fun writeByteArray_EmptyData_Success() {
        val expectedHeader = 0
        val expectedContent = generateTestData(expectedHeader)

        runTest {
            assertTrue(writer.write(expectedContent, file), "Fail to write data.")
        }

        assertFileContentSuccess(file, expectedContent)
    }

    @Test
    fun writeUint8Buffer_EmptyData_Success() {
        val expectedHeader = 0
        val expectedContent = generateTestData(expectedHeader)

        uint8Buffer = Uint8BufferImpl(expectedContent)

        runTest {
            assertTrue(writer.write(uint8Buffer!!, file), "Fail to write data.")
        }

        assertFileContentSuccess(file, expectedContent)
    }

    @Test
    fun writeByteArray_SmallData_Success() {
        val expectedHeader = 10
        val expectedContent = generateTestData(expectedHeader)

        runTest {
            assertTrue(writer.write(expectedContent, file), "Fail to write data.")
        }

        assertFileContentSuccess(file, expectedContent)
    }

    @Test
    fun writeUint8Buffer_SmallData_Success() {
        val expectedHeader = 10
        val expectedContent = generateTestData(expectedHeader)

        uint8Buffer = Uint8BufferImpl(expectedContent)

        runTest {
            assertTrue(writer.write(uint8Buffer!!, file), "Fail to write data.")
        }

        assertFileContentSuccess(file, expectedContent)
    }

    @Test
    fun writeByteArray_MediumData_Success() {
        val expectedHeader = writer.getMaxAllowedSize() / 2
        val expectedContent = generateTestData(expectedHeader)

        runTest {
            assertTrue(writer.write(expectedContent, file), "Fail to write data.")
        }

        assertFileContentSuccess(file, expectedContent)
    }

    @Test
    fun writeUint8Buffer_MediumData_Success() {
        val expectedHeader = writer.getMaxAllowedSize() / 2
        val expectedContent = generateTestData(expectedHeader)

        uint8Buffer = Uint8BufferImpl(expectedContent)

        runTest {
            assertTrue(writer.write(uint8Buffer!!, file), "Fail to write data.")
        }

        assertFileContentSuccess(file, expectedContent)
    }

    @Test
    fun writeByteArray_BigData_Fails() {
        val byteArray = generateTestData(writer.getMaxAllowedSize() + 1)

        runTest {
            assertFalse(
                writer.write(byteArray, file),
                "Data is greater than MAX_ALLOWED_SIZE(${writer.getMaxAllowedSize()} bytes) should not been written."
            )
        }
    }

    @Test
    fun writeUint8Buffer_BigData_Fails() {
        val byteArray = generateTestData(writer.getMaxAllowedSize() + 1)
        uint8Buffer = Uint8BufferImpl(byteArray)

        runTest {
            assertFalse(
                writer.write(uint8Buffer!!, file),
                "Data is greater than MAX_ALLOWED_SIZE(${writer.getMaxAllowedSize()} bytes) should not been written."
            )
        }
    }

    @Test
    fun writeByteArray_UnexistedFile_CreatesFile() {
        val byteArray = byteArrayOf(1, 2, 3, 4)

        runTest {
            assertTrue(writer.write(byteArray, file), "File should be created.")
        }
    }

    @Test
    fun writeUint8Buffer_UnexistedFile_CreatesFile() {
        val byteArray = byteArrayOf(1, 2, 3, 4)
        uint8Buffer = Uint8BufferImpl(byteArray)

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
    fun writeUint8Buffer_DestroyedUint8Buffer_Fails() {
        val buffer = Uint8BufferImpl(byteArrayOf())
        buffer.destroy()

        runTest {
            assertFalse(writer.write(buffer, file), "Destroyed uint8buffer can't be written.")
        }
    }

    @Test
    fun writeUint8Buffer_InvalidUint8Buffer_Fails() {
        val buffer = object : Uint8Buffer {
            override fun toByteArray(): ByteArray = byteArrayOf()
            override fun destroy() {}
        }

        runTest {
            assertFalse(writer.write(buffer, file), "Only Uint8BufferImpl can be written.")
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