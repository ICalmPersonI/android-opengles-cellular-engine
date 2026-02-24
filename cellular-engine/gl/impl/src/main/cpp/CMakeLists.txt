cmake_minimum_required(VERSION 3.22.1)

project("gl")

set(FETCHCONTENT_BASE_DIR
        ${CMAKE_SOURCE_DIR}/.deps
)

include(FetchContent)
FetchContent_Declare(
        glm
        GIT_REPOSITORY	https://github.com/g-truc/glm.git
        GIT_TAG 	0af55ccecd98d4e5a8d1fad7de25ba429d60e863 #refs/tags/1.0.1
)
FetchContent_MakeAvailable(glm)

add_library(${CMAKE_PROJECT_NAME} SHARED
        geometry/rect_frame/rect_frame.cpp
        geometry/rect_frame/rect_frame.h
        geometry/unit_quad/unit_quad.cpp
        geometry/unit_quad/unit_quad.h
        geometry/fullscreen_quad/fullscreen_quad.cpp
        geometry/fullscreen_quad/fullscreen_quad.h
        frame_buffer_object/frame_buffer_object.cpp
        frame_buffer_object/frame_buffer_object.h
        context/gl_context.h
        context/off_render_gl_context.cpp
        context/off_render_gl_context.h
        context/on_render_gl_context.cpp
        context/on_render_gl_context.h
        shader_program/shader_program.cpp
        shader_program/shader_program.h
        texture/read_buffer/texture_read_buffer.cpp
        texture/read_buffer/texture_read_buffer.h
        texture/write_buffer/texture_write_buffer.cpp
        texture/write_buffer/texture_write_buffer.h
        texture/texture.cpp
        texture/texture.h
        orthographic_camera/orthographic_camera.cpp
        orthographic_camera/orthographic_camera.h
        fence/fence.cpp
        fence/fence.h
        static/gl.cpp
        utils/utils.cpp
)

find_library(EGL_LIB EGL)
find_library(GLESv3_LIB GLESv3)

target_link_libraries(${CMAKE_PROJECT_NAME}
        ${EGL_LIB}
        ${GLESv3_LIB}
        android
        log
        glm::glm
)

#set(CMAKE_BUILD_TYPE Release)
#set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -O3 -ffast-math -Rpass=loop-vectorize -Rpass-missed=loop-vectorize")
#set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -O3 -ffast-math -Rpass=loop-vectorize -Rpass-missed=loop-vectorize")

set(CMAKE_BUILD_TYPE Debug)
set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -g")
set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -g")