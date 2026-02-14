cmake_minimum_required(VERSION 3.22.1)

project("dynamic_tree")

set(FETCHCONTENT_BASE_DIR
        ${CMAKE_SOURCE_DIR}/.deps
)

include(FetchContent)
FetchContent_Declare(
        box2d
        GIT_REPOSITORY https://github.com/erincatto/box2d.git
        GIT_TAG v3.1.1
)
FetchContent_MakeAvailable(box2d)

add_library(${CMAKE_PROJECT_NAME} SHARED
        dynamic_tree/dynamic_tree.cpp
        dynamic_tree/dynamic_tree.h
        placement_resolver/placement_resolver.cpp
        placement_resolver/placement_resolver.h
        utils/utils.cpp
)

target_link_libraries(${CMAKE_PROJECT_NAME}
        android
        log
        box2d
)

#set(CMAKE_BUILD_TYPE Release)
#set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -O3 -ffast-math -Rpass=loop-vectorize -Rpass-missed=loop-vectorize")
#set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -O3 -ffast-math -Rpass=loop-vectorize -Rpass-missed=loop-vectorize")

set(CMAKE_BUILD_TYPE Debug)
set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -g")
set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -g")