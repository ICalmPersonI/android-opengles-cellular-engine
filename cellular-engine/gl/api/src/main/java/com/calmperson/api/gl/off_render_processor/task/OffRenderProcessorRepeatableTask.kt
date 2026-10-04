package com.calmperson.api.gl.off_render_processor.task

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * This class behaves similarly to [OffRenderProcessorTask].
 * The only difference is that this task has the lowest priority
 * and is pushed to the back of the queue while it is active.
 *
 * @see [OffRenderProcessorTask]
 */
@OptIn(ExperimentalUuidApi::class)
abstract class OffRenderProcessorRepeatableTask(id: Uuid) : OffRenderProcessorTask(id)