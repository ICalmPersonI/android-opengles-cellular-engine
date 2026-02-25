cmake_minimum_required(VERSION 3.22.1)

project("local_storage")


add_library(${CMAKE_PROJECT_NAME} SHARED
        const.cpp
        file_reader.cpp
        file_writer.cpp
        utils.cpp
)

find_package(ZLIB REQUIRED)

target_include_directories(${CMAKE_PROJECT_NAME} PRIVATE ${ZLIB_INCLUDE_DIRS})

target_link_libraries(${CMAKE_PROJECT_NAME}
        ${ZLIB_LIBRARIES}
        android
        log)

#set(CMAKE_BUILD_TYPE Release)
#set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -O3 -ffast-math -Rpass=loop-vectorize -Rpass-missed=loop-vectorize")
#set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -O3 -ffast-math -Rpass=loop-vectorize -Rpass-missed=loop-vectorize")

set(CMAKE_BUILD_TYPE Debug)
set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -g")
set(CMAKE_CXX_FLAGS "${CMAKE_CXX_FLAGS} -g")