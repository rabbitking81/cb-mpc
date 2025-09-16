macro(link_openssl TARGET_NAME)
  if(IS_LINUX)
    set(OPENSSL_PATH "/usr/local/opt/openssl@3.2.0")
    include_directories(${OPENSSL_PATH}/include)
    target_link_libraries(${TARGET_NAME} PUBLIC ${OPENSSL_PATH}/lib64/libcrypto.a)
  endif()

  if(IS_MACOS)
    # Check for Homebrew OpenSSL paths (both Intel and Apple Silicon)
    set(OPENSSL_POSSIBLE_PATHS
      "/opt/homebrew/opt/openssl@3"
      "/opt/homebrew/opt/openssl"
      "/usr/local/opt/openssl@3.2.0"
      "/usr/local/opt/openssl@3"
      "/usr/local/opt/openssl"
    )

    foreach(OPENSSL_PATH ${OPENSSL_POSSIBLE_PATHS})
      if(EXISTS "${OPENSSL_PATH}/include/openssl/opensslv.h")
        message(STATUS "Found OpenSSL at: ${OPENSSL_PATH}")
        include_directories("${OPENSSL_PATH}/include")
        if(EXISTS "${OPENSSL_PATH}/lib/libcrypto.a")
          target_link_libraries(${TARGET_NAME} PUBLIC "${OPENSSL_PATH}/lib/libcrypto.a")
        else()
          target_link_libraries(${TARGET_NAME} PUBLIC "${OPENSSL_PATH}/lib/libcrypto.dylib")
        endif()
        break()
      endif()
    endforeach()
  endif()
endmacro(link_openssl)
