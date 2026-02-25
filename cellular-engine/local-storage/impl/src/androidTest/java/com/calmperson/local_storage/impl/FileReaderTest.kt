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
import java.util.zip.CRC32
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

    private fun crc32Checksum(data: ByteArray): Int {
        val crc = CRC32()
        val sizeBytes = ByteBuffer.allocate(4).order(ByteOrder.nativeOrder()).putInt(data.size).array()
        crc.update(sizeBytes)
        crc.update(data)
        return crc.value.toInt()
    }

    private fun generateContent(size: Int): ByteArray {
        val byteArray = ByteArray(size)
        Random.nextBytes(byteArray)
        return byteArray
    }

    /**
     * Header structure: `[4 bytes - checksum(content size + content)][4 bytes - content size]`
     * @return Header - `byteArrayOf(checksum(content size + content) + content size)`
     */
    private fun createHeader(data: ByteArray, size: Int): ByteArray {
        val header = ByteBuffer.allocate(8).order(ByteOrder.nativeOrder())
        val checksum = crc32Checksum(data)
        header.putInt(checksum)
        header.putInt(size)
        return header.array()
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
    fun read_ContentLengthIs10_Success() {
        val expectedContent = generateContent(10)
        val header = createHeader(expectedContent, expectedContent.size)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(header + expectedContent)

        runTest {
            readAndAssertContent(expectedContent)
        }
    }

    @Test
    fun readAsUint8Buffer_ContentLengthIs10_Success() {
        val expectedContent = generateContent(10)
        val header = createHeader(expectedContent, expectedContent.size)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(header + expectedContent)

        runTest {
            readAsUint8BufferAndAssertContent(expectedContent)
        }
    }

    @Test
    fun read_ContentLengthIs50PercentOfAllowed_Success() {
        val expectedContent = generateContent(reader.getMaxAllowedSize() / 2)
        val header = createHeader(expectedContent, expectedContent.size)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(header + expectedContent)

        runTest {
            readAndAssertContent(expectedContent)
        }
    }

    @Test
    fun readAsUint8Buffer_ContentLengthIs50PercentOfAllowed_Success() {
        val expectedContent = generateContent(reader.getMaxAllowedSize() / 2)
        val header = createHeader(expectedContent, expectedContent.size)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(header + expectedContent)

        runTest {
            readAsUint8BufferAndAssertContent(expectedContent)
        }
    }

    @Test
    fun read_ContentLengthExceedsAllowed_Fails() {
        val expectedContent = generateContent(reader.getMaxAllowedSize() + 1)
        val header = createHeader(expectedContent, expectedContent.size)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(header + expectedContent)

        runTest {
            val retrievedBytes = reader.read(file)
            assertNull(retrievedBytes, "File is greater than MAX_ALLOWED_SIZE(${reader.getMaxAllowedSize()} bytes) should not been read.")
        }
    }

    @Test
    fun readAsUint8Buffer_ContentLengthExceedsAllowed_Fails() {
        val expectedContent = generateContent(reader.getMaxAllowedSize() + 1)
        val header = createHeader(expectedContent, expectedContent.size)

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
    fun read_EmptyContent_Fails() {
        val expectedContent = generateContent(0)
        val header = createHeader(expectedContent, expectedContent.size)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(header + expectedContent)

        runTest {
            assertNull(reader.read(file), "File should not be read.")
        }
    }

    @Test
    fun readAsUint8Buffer_EmptyContent_Fails() {
        val expectedContent = generateContent(0)
        val header = createHeader(expectedContent, expectedContent.size)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(header + expectedContent)

        runTest {
            uint8Buffer = reader.readAsUint8Buffer(file)
            assertNull(uint8Buffer, "File should not be read.")
        }
    }

    @Test
    fun read_ContentDoesNotEqualActual_Fails() {
        val expectedContent = generateContent(reader.getMaxAllowedSize() / 2)
        val header = createHeader(byteArrayOf(1, 2, 3, 4, 5), expectedContent.size)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(header + expectedContent)


        runTest {
            assertNull(reader.read(file), "File should not be read.")
        }
    }

    @Test
    fun readAsUint8Buffer_ContentDoesNotEqualActual_Fails() {
        val expectedContent = generateContent(reader.getMaxAllowedSize() / 2)
        val header = createHeader(byteArrayOf(1, 2, 3, 4, 5), expectedContent.size)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(header + expectedContent)

        runTest {
            uint8Buffer = reader.readAsUint8Buffer(file)
            assertNull(uint8Buffer, "File should not be read.")
        }
    }

    @Test
    fun read_ContentLengthLessThanActual_Fails() {
        val expectedContent = generateContent(reader.getMaxAllowedSize() / 2)
        val header = createHeader(expectedContent, 20)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(header + expectedContent)


        runTest {
            assertNull(reader.read(file), "File should not be read.")
        }
    }

    @Test
    fun readAsUint8Buffer_ContentLengthLessThanActual_Fails() {
        val expectedContent = generateContent(reader.getMaxAllowedSize() / 2)
        val header = createHeader(expectedContent, 20)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(header + expectedContent)

        runTest {
            uint8Buffer = reader.readAsUint8Buffer(file)
            assertNull(uint8Buffer, "File should not be read.")
        }
    }

    @Test
    fun read_ContentLengthExceedsActual_Fails() {
        val expectedContent = generateContent(reader.getMaxAllowedSize() / 2)
        val header = createHeader(expectedContent, expectedContent.size + 40)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(header + expectedContent)

        runTest {
            val retrievedBytes = reader.read(file)
            assertNull(retrievedBytes, "File should not be read.")
        }
    }

    @Test
    fun readAsUint8Buffer_ContentLengthExceedsActual_Fails() {
        val expectedContent = generateContent(reader.getMaxAllowedSize() / 2)
        val header = createHeader(expectedContent, expectedContent.size + 40)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(header + expectedContent)

        runTest {
            uint8Buffer = reader.readAsUint8Buffer(file)
            assertNull(uint8Buffer, "File should not be read.")
        }
    }

    @Test
    fun read_ContentLenIsZero_Fails() {
        val expectedContent = generateContent(reader.getMaxAllowedSize() / 2)
        val header = createHeader(expectedContent, 0)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(header + expectedContent)

        runTest {
            val retrievedBytes = reader.read(file)
            assertNull(retrievedBytes, "File should not be read.")
        }
    }

    @Test
    fun readAsUint8Buffer_ContentLenIsZero_Fails() {
        val expectedContent = generateContent(reader.getMaxAllowedSize() / 2)
        val header = createHeader(expectedContent, 0)

        assertTrue(file.createNewFile(), "File has not been created.")
        file.writeBytes(header + expectedContent)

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