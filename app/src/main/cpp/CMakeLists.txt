cmake_minimum_required(VERSION 3.22)
project(monora LANGUAGES CXX)

set(TAGLIB_ROOT ${CMAKE_CURRENT_SOURCE_DIR}/../../../../third_party/taglib)

set(BUILD_SHARED_LIBS OFF)
set(BUILD_EXAMPLES OFF)
set(BUILD_BINDINGS OFF)
set(BUILD_TESTING OFF)
set(WITH_ZLIB OFF)

add_subdirectory(${TAGLIB_ROOT} taglib-build)

set(MONORA_SOURCES
    bridge/MonoraNative.cpp
    bridge/TagBridge.cpp
    bridge/ScannerBridge.cpp
    bridge/LrcBridge.cpp
    engine/AudioDecoder.cpp
    engine/OutputStage.cpp
    engine/PlayerEngine.cpp
    library/Scanner.cpp
    tags/TagReader.cpp
    lyrics/LrcParser.cpp
)

add_library(monora SHARED ${MONORA_SOURCES})

file(GLOB_RECURSE TAGLIB_HEADER_PATHS ${TAGLIB_ROOT}/taglib/*.h)
set(TAGLIB_INCLUDE_DIRS "")
foreach(headerPath ${TAGLIB_HEADER_PATHS})
    get_filename_component(headerDir ${headerPath} DIRECTORY)
    list(APPEND TAGLIB_INCLUDE_DIRS ${headerDir})
endforeach()
list(REMOVE_DUPLICATES TAGLIB_INCLUDE_DIRS)

target_include_directories(monora PRIVATE
    ${CMAKE_CURRENT_SOURCE_DIR}
    ${TAGLIB_ROOT}
    ${TAGLIB_INCLUDE_DIRS}
    ${CMAKE_BINARY_DIR}/taglib-build
)

target_compile_features(monora PRIVATE cxx_std_17)
target_compile_options(monora PRIVATE -O2 -fexceptions -frtti -Wall -Wextra)

find_library(android-log log)
find_library(android-mediandk mediandk)
find_library(android-aaudio aaudio)
target_link_libraries(monora PRIVATE
    ${android-log}
    ${android-mediandk}
    ${android-aaudio}
    tag
)
