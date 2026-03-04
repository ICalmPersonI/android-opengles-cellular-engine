package com.calmperson.api.gl.off_render_processor.task

import com.calmperson.api.gl.Gl3
import com.calmperson.api.gl.fence.Fence
import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.geomenty.FullscreenQuad
import java.util.UUID

abstract class OffRenderProcessorTask(
    val id: UUID,
    protected var fence: Fence? = null,
    protected var _startTimestamp: Long? = null,
) {

    val startTimestamp: Long?
        get() = _startTimestamp

    abstract suspend fun begin(fbo: FrameBufferObject, fullscreenQuad: FullscreenQuad, gl3: Gl3, fenceFactory: () -> (Fence))

    open suspend fun onEnd() {
        fence?.destroy()
        fence = null
    }

    suspend fun isComplete(): Boolean {
        return fence?.isComplete() ?: false
    }

    fun isIdle(): Boolean {
        return fence == null
    }

    abstract suspend fun destroy()
}