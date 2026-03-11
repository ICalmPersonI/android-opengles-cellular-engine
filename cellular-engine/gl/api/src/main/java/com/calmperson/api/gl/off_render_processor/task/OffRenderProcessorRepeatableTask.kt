package com.calmperson.api.gl.off_render_processor.task

import java.util.UUID

/**
 * This class behaves similarly to [OffRenderProcessorTask].
 * The only difference is that this task has the lowest priority
 * and is pushed to the back of the queue while it is active.
 *
 * @see [OffRenderProcessorTask]
 */
abstract class OffRenderProcessorRepeatableTask(id: UUID) : OffRenderProcessorTask(id)