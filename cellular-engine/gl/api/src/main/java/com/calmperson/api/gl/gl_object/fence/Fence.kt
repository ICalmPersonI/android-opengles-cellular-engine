package com.calmperson.api.gl.gl_object.fence

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.gl_object.NonBindable

/**
 * Represents a GPU synchronization fence.
 *
 * A fence marks a point in the GPU command queue. Once all commands submitted
 * before the fence are completed, the fence is considered complete (`isComplete() = true`).
 *
 * Fences can also be used by the CPU to check the status of GPU execution
 * or to wait until the GPU has reached this point in the queue.
 */
interface Fence : NonBindable {

    /**
     * Checks whether this fence has been reached by the GPU.
     *
     * By default, this method polls the fence (`timeout = 0L`) and returns immediately.
     * If a non-zero timeout is provided, the CPU will wait up to the specified time
     * for the fence to complete. Note that waiting may block the CPU and can potentially
     * cause a deadlock if used incorrectly.
     *
     * This method must only be invoked within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @param timeout Maximum time in milliseconds to wait for the fence to complete. Default is `0L` (non-blocking poll).
     * @return `true` if the fence is complete, `false` otherwise.
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun isComplete(timeout: Long = 0L): Boolean
    /**
     * This method must only be invoked within [OffRenderGlContextScope] or [OnRenderGlContextScope].
     *
     * @see OnRenderGlContextScope
     * @see OffRenderGlContextScope
     */
    fun destroy()
}