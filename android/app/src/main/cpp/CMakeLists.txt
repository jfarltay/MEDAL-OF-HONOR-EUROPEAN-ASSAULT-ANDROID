cmake_minimum_required(VERSION 3.22.1)
project(moh_android_bridge LANGUAGES C)

add_library(moh_android_bridge SHARED input_bridge.c)
find_library(log-lib log)
target_link_libraries(moh_android_bridge PRIVATE ${log-lib} m)
target_compile_features(moh_android_bridge PRIVATE c_std_11)
