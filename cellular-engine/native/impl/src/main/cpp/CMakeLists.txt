cmake_minimum_required(VERSION 3.22.1)

project("native_impl")

set(FETCHCONTENT_BASE_DIR
        ${CMAKE_SOURCE_DIR}/.deps
)

add_library(${CMAKE_PROJECT_NAME} SHARED
        spatial_grid/processor/spatial_grid_processor.cpp
        spatial_grid/processor/spatial_grid_processor.h
        spatial_grid/processor/extended_texture_buffer.cpp
        spatial_grid/processor/extended_texture_buffer.h
        spatial_grid/spatial_grid.cpp
        spatial_grid/spatial_grid.h
        utils/spatial_object_allocator/spatial_object_allocator.h
        utils/greedy_region_iterator/greedy_region_iterator.h
        utils/utils.cpp
)

find_library(EGL_LIB EGL)
find_library(GLESv3_LIB GLESv3)

target_link_libraries(${CMAKE_PROJECT_NAME}
        ${EGL_LIB}
        ${GLESv3_LIB}
        android
        log
)

#set(CMAKE_BUILD_TYPE Release)
#set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -O3 -ffast-math -Rpass=loop-vectorize -Rpass-missed=loop-vectorize")
#set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -O3 -ffast-math -Rpass=loop-vectorize -Rpass-missed=loop-vectorize")

set(CMAKE_BUILD_TYPE Debug)
set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -g")
set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -g")