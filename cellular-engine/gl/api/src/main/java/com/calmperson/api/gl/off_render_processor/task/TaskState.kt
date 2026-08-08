package com.calmperson.api.gl.off_render_processor.task

sealed interface TaskState {
    object Idle : TaskState
    object Processing : TaskState
    object Complete : TaskState
}