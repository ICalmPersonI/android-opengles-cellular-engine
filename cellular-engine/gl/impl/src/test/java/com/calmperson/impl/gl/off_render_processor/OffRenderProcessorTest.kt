package com.calmperson.impl.gl.off_render_processor

import com.calmperson.api.gl.coroutine_scope.GlContextScope
import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue
import com.calmperson.api.gl.gl_object.Gl3
import com.calmperson.api.gl.gl_object.GlObject
import com.calmperson.api.gl.gl_object.fence.Fence
import com.calmperson.api.gl.gl_object.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.gl_object.geomenty.FullscreenQuad
import com.calmperson.api.gl.gl_object.texture.Texture
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorRepeatableTask
import com.calmperson.api.gl.off_render_processor.task.OffRenderProcessorTask
import com.calmperson.impl.gl.fake_gl_object_factory.FakeGlObjectFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.rules.Timeout
import java.util.UUID
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class OffRenderProcessorTest {

    @Rule
    @JvmField
    val timeout: Timeout? = Timeout.seconds(5)

    private val rand = Random(54)
    private lateinit var testDispatcher: TestDispatcher
    private lateinit var offRenderGlContextScope: OffRenderGlContextScope
    private lateinit var offRenderProcessor: OffRenderProcessor

    private var hasBeenFullScreenQuadDestroyed = false
    private var hasBeenFrameBufferObjectDestroyed = false

    @Before
    fun setUp() {
        testDispatcher = StandardTestDispatcher()
        Dispatchers.setMain(testDispatcher)

        offRenderGlContextScope = object : OffRenderGlContextScope {
            override val deferredDeletionQueue: DeferredDeletionQueue
                get() = object : DeferredDeletionQueue {
                    override fun enqueue(vararg glObject: GlObject) {}
                    override fun flush() {}
                }

            override fun startMainLoop(block: () -> GlContextScope.MainLoopStatus) {}

            override suspend fun stopMainLoop() {}

            override suspend fun <T> execute(block: () -> T): T = block.invoke()

            override fun isMainLoopActive(): Boolean = false

            override fun setDelay(ms: Long) {}

            override fun shutdown() {}

        }

        offRenderProcessor = OffRenderProcessorImpl(
            offRenderGlContextScope = offRenderGlContextScope,
            glObjectFactory = FakeGlObjectFactory(
                createFence = {
                    object : Fence {
                        override fun isComplete(timeout: Long): Boolean = true
                        override fun destroy() {}

                    }
                },
                createFullScreenQuad = {
                    object : FullscreenQuad {
                        override fun bind() {}
                        override fun draw() {}
                        override fun destroy() {
                            hasBeenFullScreenQuadDestroyed = true
                        }

                    }
                },
                createFrameBufferObject = {
                    object : FrameBufferObject {
                        override fun bind() {}
                        override fun attachTexture(texture: Texture, index: Int) {}
                        override fun detachTexture(index: Int) {}
                        override fun setActiveTextureAttachments(number: Int) {}
                        override fun destroy() {
                            hasBeenFrameBufferObjectDestroyed = true
                        }
                    }
                }
            )
        )
    }

    private fun createTasks(
        number: Int,
        onEnd: (index: Int, taskId: UUID) -> Unit = { _, _ -> },
        release: (index: Int, taskId: UUID) -> Unit = { _, _ -> }
    ): Array<OffRenderProcessorTask> {
        return Array(number) { i ->
            object : OffRenderProcessorTask(
                id = UUID.randomUUID()
            ) {
                override fun begin(
                    fbo: FrameBufferObject,
                    fullscreenQuad: FullscreenQuad,
                    gl3: Gl3
                ) { }
                override fun onEnd() {
                    onEnd.invoke(i, id)
                }
                override fun release() {
                    release.invoke(i, id)
                }
            }
        }
    }

    private fun createRepeatableTasks(
        number: Int,
        onEnd: (index: Int, taskId: UUID) -> Unit = { _, _ -> },
        release: (index: Int, taskId: UUID) -> Unit = { _, _ -> }
    ): Array<OffRenderProcessorRepeatableTask> {
        return Array(number) { i ->
            object : OffRenderProcessorRepeatableTask(
                id = UUID.randomUUID()
            ) {
                override fun begin(
                    fbo: FrameBufferObject,
                    fullscreenQuad: FullscreenQuad,
                    gl3: Gl3
                ) { }
                override fun onEnd() {
                    onEnd.invoke(i, id)
                }
                override fun release() {
                    release.invoke(i, id)
                }
            }
        }
    }

    @Test
    fun pushTask_stressMix_tasksCompleteSuccessfully() = runTest {
        val oneShotTaskNumber = 500
        val repeatableTaskNumber = 100
        val repeatLimit = 100

        val oneShotCompleted = BooleanArray(oneShotTaskNumber)
        val oneShotDestroyed = BooleanArray(oneShotTaskNumber)

        val repeatableCompletedCount = IntArray(repeatableTaskNumber)
        val repeatableDestroyed = BooleanArray(repeatableTaskNumber)

        val oneShotTasks = createTasks(
            number = oneShotTaskNumber,
            onEnd = { index, _ -> oneShotCompleted[index] = true },
            release = { index, _ -> oneShotDestroyed[index] = true }
        )

        val repeatableTasks = createRepeatableTasks(
            number = repeatableTaskNumber,
            onEnd = { index, taskId ->
                val newCount = ++repeatableCompletedCount[index]
                if (newCount == repeatLimit) {
                    //offRenderProcessor.cancelTask(taskId)
                }
            },
            release = { index, _ -> repeatableDestroyed[index] = true }
        )

        oneShotTasks.forEach { task ->
            val frameIndex = rand.nextInt(0, oneShotTaskNumber).toLong()
            offRenderProcessor.pushTask(frameIndex, task)
        }

        repeatableTasks.forEach { task ->
            val frameIndex = rand.nextInt(0, oneShotTaskNumber).toLong()
            offRenderProcessor.pushTask(frameIndex, task)
        }

        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(oneShotCompleted.all { it })
        assertTrue(oneShotDestroyed.all { it })

        assertTrue(repeatableCompletedCount.all { it == repeatLimit })
        assertTrue(repeatableDestroyed.all { it })
    }

    @Test
    fun pushTask_SeveralTasksMultiplyQueues_TasksCompleteSuccessfully() = runTest {
        val taskNumber = 100
        val taskDestroyed = BooleanArray(taskNumber)
        val taskCompleted = BooleanArray(taskNumber)
        val tasks = createTasks(
            number = taskNumber,
            onEnd = { index, _ -> taskCompleted[index] = true },
            release = { index, _ -> taskDestroyed[index] = true }
        )

        tasks.forEachIndexed { index, task -> offRenderProcessor.pushTask(index.toLong(), task) }

        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(taskCompleted.all { it })
        assertTrue(taskDestroyed.all { it })
    }

    @Test
    fun pushTask_SeveralRepeatableTasksMultiplyQueues_TaskCompletesSuccessfully() = runTest {
        val taskNumber = 100
        val repeatLimit = 100
        val taskDestroyed = BooleanArray(taskNumber)
        val taskCompletedCount = IntArray(taskNumber)
        val tasks = createRepeatableTasks(
            number = taskNumber,
            onEnd = { index, taskId ->
                val newCount = ++taskCompletedCount[index]
                if (newCount == repeatLimit) {
                    //offRenderProcessor.cancelTask(taskId)
                }
            },
            release = { index, _ -> taskDestroyed[index] = true }
        )

        tasks.forEachIndexed { index, task -> offRenderProcessor.pushTask(index.toLong(), task) }

        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(taskCompletedCount.all { it == repeatLimit })
        assertTrue(taskDestroyed.all { it })
    }

    @Test
    fun pushTask_SeveralTasksSingleQueue_TasksCompleteSuccessfully() = runTest {
        val taskNumber = 100
        val taskDestroyed = BooleanArray(taskNumber)
        val taskCompleted = BooleanArray(taskNumber)
        val tasks = createTasks(
            number = taskNumber,
            onEnd = { index, _ -> taskCompleted[index] = true },
            release = { index, _ -> taskDestroyed[index] = true }
        )

        tasks.forEach { task -> offRenderProcessor.pushTask(0L, task) }

        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(taskCompleted.all { it })
        assertTrue(taskDestroyed.all { it })
    }

    @Test(timeout = 10000)
    fun pushTask_SeveralRepeatableTasksSingleQueue_TaskCompletesSuccessfully() = runTest {
        val taskNumber = 100
        val repeatLimit = 100
        val taskDestroyed = BooleanArray(taskNumber)
        val taskCompletedCount = IntArray(taskNumber)
        val tasks = createRepeatableTasks(
            number = taskNumber,
            onEnd = { index, taskId ->
                val newCount = ++taskCompletedCount[index]
                if (newCount == repeatLimit) {
                    //offRenderProcessor.cancelTask(taskId)
                }
            },
            release = { index, _ -> taskDestroyed[index] = true }
        )

        tasks.forEach { task -> offRenderProcessor.pushTask(0L, task) }

        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(taskCompletedCount.all { it == repeatLimit })
        assertTrue(taskDestroyed.all { it })
    }

    @Test
    fun cancelTask_TaskCancelsSuccessfully() = runTest {
        var taskComplete = false
        var taskDestroyed = false
        val task = createRepeatableTasks(
            number = 1,
            onEnd = { _, _ -> taskComplete = true },
            release = { _, _ -> taskDestroyed = true }
        )[0]

        offRenderProcessor.pushTask(1, task)
        offRenderProcessor.cancelTask(task.id)

        testDispatcher.scheduler.advanceUntilIdle()

        assertFalse(taskComplete)
        assertTrue(taskDestroyed)
    }

    @Test
    fun isActive_True() = runTest {
        val task = createTasks(1)[0]

        offRenderProcessor.pushTask(1, task)
        assertTrue(offRenderProcessor.isTaskActive(task.id))

        offRenderProcessor.cancelTask(task.id)

        testDispatcher.scheduler.advanceUntilIdle()
    }

    @Test
    fun release_SingleQueue_ReleasesSuccessfully() = runTest {
        val taskNumber = 100
        val tasks = createRepeatableTasks(
            number = taskNumber,
        )
        tasks.forEach { task -> offRenderProcessor.pushTask(0L, task) }
        offRenderProcessor.release()

        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(hasBeenFullScreenQuadDestroyed)
        assertTrue(hasBeenFrameBufferObjectDestroyed)
    }

    @Test
    fun release_MultiplyQueues_ReleasesSuccessfully() = runTest {
        val taskNumber = 100
        val tasks = createRepeatableTasks(
            number = taskNumber,
        )
        tasks.forEachIndexed { index, task -> offRenderProcessor.pushTask(index.toLong(), task) }
        offRenderProcessor.release()

        testDispatcher.scheduler.advanceUntilIdle()

        assertTrue(hasBeenFullScreenQuadDestroyed)
        assertTrue(hasBeenFrameBufferObjectDestroyed)
    }


    @After
    fun tearDown() {
        Dispatchers.resetMain()

        hasBeenFullScreenQuadDestroyed = false
        hasBeenFrameBufferObjectDestroyed = false
    }

}