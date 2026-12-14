cmake_minimum_required(VERSION 3.22.1)
project("esmfamil_native" LANGUAGES C CXX)

set(CMAKE_C_STANDARD 11)
set(CMAKE_C_STANDARD_REQUIRED ON)
set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

add_library(
    esmfamil_native
    SHARED
    esm_famil_core.cpp
    esm_famil_native.c
)

find_library(log-lib log)

target_include_directories(esmfamil_native PRIVATE ${CMAKE_CURRENT_SOURCE_DIR})

target_link_libraries(
    esmfamil_native
    ${log-lib}
)
