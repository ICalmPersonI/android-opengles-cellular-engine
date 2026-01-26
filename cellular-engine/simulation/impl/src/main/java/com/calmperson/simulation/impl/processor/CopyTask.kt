package com.calmperson.simulation.impl.processor

import com.calmperson.api.gl.fence.Fence
import com.calmperson.api.gl.texture.Texture
import java.util.UUID

class CopyTask(
    override val id: UUID,
    override var fence: Fence? = null,
    val from: Texture,
    val to: Texture
) : SimulationProcessorTask {

    override suspend fun destroy() {
        fence?.destroy()
    }

}