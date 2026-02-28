package com.calmperson.impl.gl.camera

import com.calmperson.api.gl.camera.OrthographicCamera

object OrthographicCameraFactory {

    fun create(): OrthographicCamera {
        return OrthographicCameraImpl()
    }

}