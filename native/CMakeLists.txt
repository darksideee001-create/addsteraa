cmake_minimum_required(VERSION 3.18)
project(nativebridge CXX)

add_library(nativebridge SHARED src/native_bridge.cpp)

target_compile_options(nativebridge PRIVATE -fvisibility=hidden -O2)
