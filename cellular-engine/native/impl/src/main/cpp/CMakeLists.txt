cmake_minimum_required(VERSION 3.22.1)

project("native_impl")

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
        color_indices_texture_buffer_updater/color_indices_texture_buffer_updater.cpp
        spatial_grid/processor/spatial_grid_processor.cpp
        spatial_grid/processor/spatial_grid_processor.h
        spatial_grid/processor/extended_texture_buffer_chunk.cpp
        spatial_grid/processor/extended_texture_buffer_chunk.h
        spatial_grid/processor/texture_buffer.h
        spatial_grid/spatial_grid.cpp
        spatial_grid/spatial_grid.h
        open_gl/frame_buffer_object.h
        open_gl/open_gl_context.h
        open_gl/quad.h
        open_gl/shader_program.h
        open_gl/texture.h
        open_gl/greedy_region_iterator.h
        utils/spatial_object_allocator.h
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

set(CMAKE_BUILD_TYPE Release)
set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -O3 -ffast-math -Rpass=loop-vectorize -Rpass-missed=loop-vectorize")
set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -O3 -ffast-math -Rpass=loop-vectorize -Rpass-missed=loop-vectorize")

#set(CMAKE_BUILD_TYPE Debug)
#set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -g")
#set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -g")