package com.calmperson.local_storage.impl

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.calmperson.local_storage.api.file.FileReader
import com.calmperson.uint8_buffer.api.Uint8Buffer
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
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
internal class FileReaderTest {

    private lateinit var context: Context
    private lateinit var reader: FileReader
    private lateinit var testDispatcher: TestDispatcher

    private lateinit var file: File

    private var uint8Buffer: Uint8Buffer? = null

    @OptIn(ExperimentalCoroutinesApi::class)
    @Before
    fun setUp() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        reader = FileReaderImpl()

        testDispatcher = UnconfinedTestDispatcher()
        Dispatchers.setMain(testDispatcher)

        file = File(context.filesDir, "test_native.bin")
    }

    private fun generateTestData(size: Int): Pair<ByteArray, ByteArray> {
        val byteArray = ByteArray(size)
        Random.nextBytes(byteArray)

        val header = createHeader(size)
        return Pair(header, byteArray)
    }

    private fun createHeader(value: Int): ByteArray {
        return ByteBuffer.allocate(4).order(ByteOrder.nativeOrder()).putInt(value).array()
    }

    private suspend fun readAndAssertContent(expected: ByteArray) {
        val actualContent = reader.read(file)
        assertNotNull(actualContent, "File has not been read successfully.")
        assertContentEquals(expected, actualContent)
    }

    private suspend fun readAsUint8BufferAndAssertContent(expected: ByteArray) {
        uint8Buffer = reader.readAsUint8Buffer(file)
        assertNotNull(uint8Buffer, "File has not been read successfully.")
        val actualContent = uint8Buffer!!.toByteArray()
        assertContentEquals(expected, actualContent)
    }

    @Test
    fun read_SmallData_Success() {
        val (header, expectedContent) = generateTestData(10)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(header + expectedContent)

        runTest {
            readAndAssertContent(expectedContent)
        }
    }

    @Test
    fun readAsUint8Buffer_SmallData_Success() {
        val (header, expectedContent) = generateTestData(10)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(header + expectedContent)

        runTest {
            readAsUint8BufferAndAssertContent(expectedContent)
        }
    }

    @Test
    fun read_MediumData_Success() {
        val (header, expectedContent) = generateTestData(reader.getMaxAllowedSize() / 2)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(header + expectedContent)

        runTest {
            readAndAssertContent(expectedContent)
        }
    }

    @Test
    fun readAsUint8Buffer_MediumData_Success() {
        val (header, expectedContent) = generateTestData(reader.getMaxAllowedSize() / 2)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(header + expectedContent)

        runTest {
            readAsUint8BufferAndAssertContent(expectedContent)
        }
    }

    @Test
    fun read_BigData_Fails() {
        val (header, expectedContent) = generateTestData(reader.getMaxAllowedSize() + 1)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(header + expectedContent)

        runTest {
            val retrievedBytes = reader.read(file)
            assertNull(retrievedBytes, "File is greater than MAX_ALLOWED_SIZE(${reader.getMaxAllowedSize()} bytes) should not been read.")
        }
    }

    @Test
    fun readAsUint8Buffer_BigData_Fails() {
        val (header, expectedContent) = generateTestData(reader.getMaxAllowedSize() + 1)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(header + expectedContent)

        runTest {
            uint8Buffer = reader.readAsUint8Buffer(file)
            assertNull(uint8Buffer, "File is greater than MAX_ALLOWED_SIZE(${reader.getMaxAllowedSize()} bytes) should not been read.")
        }
    }

    @Test
    fun read_UnexistedFile_Fails() {
        runTest {
            assertNull(reader.read(file), "File should not be created.")
        }
    }

    @Test
    fun readAsUint8Buffer_UnexistedFile_Fails() {
        runTest {
            uint8Buffer = reader.readAsUint8Buffer(file)
            assertNull(uint8Buffer, "File should not be created.")
        }
    }

    @Test
    fun read_InvalidDirectory_Fails() {
        val file = File("invalid/dir", "test_native.bin")
        runTest {
            assertNull(reader.read(file), "File should not be created.")
        }
    }

    @Test
    fun readAsUint8Buffer_InvalidDirectory_Fails() {
        val file = File("invalid/dir", "test_native.bin")
        runTest {
            uint8Buffer = reader.readAsUint8Buffer(file)
            assertNull(uint8Buffer, "File should not be created.")
        }
    }

    @Test
    fun read_EmptyData_Fails() {
        val (header, expectedContent) = generateTestData(reader.getMaxAllowedSize() + 1)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(header + expectedContent)

        runTest {
            assertNull(reader.read(file), "File should not be read.")
        }
    }

    @Test
    fun readAsUint8Buffer_EmptyData_Fails() {
        val (header, expectedContent) = generateTestData(reader.getMaxAllowedSize() + 1)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(header + expectedContent)

        runTest {
            uint8Buffer = reader.readAsUint8Buffer(file)
            assertNull(uint8Buffer, "File should not be read.")
        }
    }

    @Test
    fun read_ContentLenIsSmallerThanRealContentSize_Success() {
        val (header, expectedContent) = generateTestData(reader.getMaxAllowedSize() / 2)
        val contentLen = createHeader(20)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(contentLen + expectedContent)


        runTest {
            readAndAssertContent(expectedContent.sliceArray(0 until 20))
        }
    }

    @Test
    fun readAsUint8Buffer_ContentLenIsSmallerThanRealContentSize_Success() {
        val (header, expectedContent) = generateTestData(reader.getMaxAllowedSize() / 2)
        val contentLen = createHeader(20)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(contentLen + expectedContent)

        runTest {
            readAsUint8BufferAndAssertContent(expectedContent.sliceArray(0 until 20))
        }
    }

    @Test
    fun read_ContentLenIsGreaterThanRealContentLen_Fails() {
        val (header, expectedContent) = generateTestData(reader.getMaxAllowedSize() / 2)
        val contentLen = createHeader(expectedContent.size + 40)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(contentLen + expectedContent)

        runTest {
            val retrievedBytes = reader.read(file)
            assertNull(retrievedBytes, "File should not be read.")
        }
    }

    @Test
    fun readAsUint8Buffer_ContentLenIsGreaterThanRealContentLen_Fails() {
        val (header, expectedContent) = generateTestData(reader.getMaxAllowedSize() / 2)
        val contentLen = createHeader(expectedContent.size + 40)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(contentLen + expectedContent)

        runTest {
            uint8Buffer = reader.readAsUint8Buffer(file)
            assertNull(uint8Buffer, "File should not be read.")
        }
    }

    @Test
    fun read_ContentLenIsZero_Fails() {
        val (header, expectedContent) = generateTestData(reader.getMaxAllowedSize() / 2)
        val contentLen = createHeader(0)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(contentLen + expectedContent)

        runTest {
            val retrievedBytes = reader.read(file)
            assertNull(retrievedBytes, "File should not be read.")
        }
    }

    @Test
    fun readAsUint8Buffer_ContentLenIsZero_Fails() {
        val (header, expectedContent) = generateTestData(reader.getMaxAllowedSize() / 2)
        val contentLen = createHeader(0)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(contentLen + expectedContent)

        runTest {
            uint8Buffer = reader.readAsUint8Buffer(file)
            assertNull(uint8Buffer, "File should not be read.")
        }
    }

    @Test
    fun getMaxAllowedSize_Success() {
        val expected = 8192 * 8192
        assertEquals(expected, reader.getMaxAllowedSize())
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @After
    fun cleanup() {
        context.filesDir.deleteRecursively()
        Dispatchers.resetMain()

        uint8Buffer?.destroy()
    }

}