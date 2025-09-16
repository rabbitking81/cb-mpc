cmake_minimum_required(VERSION 3.16)

project(cbmpc-kotlin-jni VERSION 0.1.0 LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# Find JNI
find_package(JNI REQUIRED)

# Find CB-MPC library
find_library(CBMPC_LIB
    NAMES cbmpc
    PATHS
        $ENV{HOME}/cbmpc/lib
        /usr/local/opt/cbmpc/lib
        /opt/homebrew/opt/cbmpc/lib
    REQUIRED
)

find_path(CBMPC_INCLUDE_DIR
    NAMES cbmpc/core/cmem.h
    PATHS
        $ENV{HOME}/cbmpc/include
        /usr/local/opt/cbmpc/include
        /opt/homebrew/opt/cbmpc/include
    REQUIRED
)

# Platform-specific OpenSSL setup
if(APPLE)
    # Check for Homebrew paths (both Intel and Apple Silicon)
    set(HOMEBREW_PATHS
        /opt/homebrew/opt/openssl@3
        /opt/homebrew/opt/openssl
        /usr/local/opt/openssl@3
        /usr/local/opt/openssl
    )

    find_library(OPENSSL_CRYPTO_LIB
        NAMES crypto
        PATHS ${HOMEBREW_PATHS}
        PATH_SUFFIXES lib
        REQUIRED
    )
    find_path(OPENSSL_INCLUDE_DIR
        NAMES openssl/opensslv.h
        PATHS ${HOMEBREW_PATHS}
        PATH_SUFFIXES include
        REQUIRED
    )
elseif(UNIX AND NOT ANDROID)
    find_library(OPENSSL_CRYPTO_LIB
        NAMES crypto
        PATHS /usr/local/lib64 /usr/local/lib
        REQUIRED
    )
    find_path(OPENSSL_INCLUDE_DIR
        NAMES openssl/opensslv.h
        PATHS /usr/local/include
        REQUIRED
    )
else()
    find_package(OpenSSL REQUIRED)
    set(OPENSSL_CRYPTO_LIB OpenSSL::Crypto)
endif()

# Include directories
include_directories(${JNI_INCLUDE_DIRS})
include_directories(${CBMPC_INCLUDE_DIR})
include_directories(${OPENSSL_INCLUDE_DIR})

# Source files
file(GLOB_RECURSE JNI_SOURCES "*.cpp" "*.h")

# Create shared library
add_library(cbmpc-kotlin-jni SHARED ${JNI_SOURCES})

# Link libraries
target_link_libraries(cbmpc-kotlin-jni
    ${CBMPC_LIB}
    ${OPENSSL_CRYPTO_LIB}
    ${CMAKE_DL_LIBS}
)

# Platform-specific settings
if(APPLE)
    set_target_properties(cbmpc-kotlin-jni PROPERTIES
        SUFFIX ".dylib"
    )
elseif(UNIX)
    set_target_properties(cbmpc-kotlin-jni PROPERTIES
        SUFFIX ".so"
    )
elseif(WIN32)
    set_target_properties(cbmpc-kotlin-jni PROPERTIES
        SUFFIX ".dll"
    )
endif()

# Compiler flags
target_compile_options(cbmpc-kotlin-jni PRIVATE
    -std=c++17
    -Wno-switch
    -Wno-parentheses
    -Wno-attributes
    -Wno-deprecated-declarations
    -DNO_DEPRECATED_OPENSSL
)

if(CMAKE_CXX_COMPILER_ID MATCHES "Clang")
    target_compile_options(cbmpc-kotlin-jni PRIVATE
        -march=native
    )
endif()