package com.coinbase.cbmpc.native

import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

/**
 * Native library loader for CB-MPC JNI library
 */
object NativeLibrary {
    private var isLoaded = false

    @JvmStatic
    @Synchronized
    fun load() {
        if (isLoaded) return

        try {
            // Try loading from system library path first
            System.loadLibrary("cbmpc-kotlin-jni")
            isLoaded = true
        } catch (e: UnsatisfiedLinkError) {
            // Extract and load from resources
            loadFromResources()
        }
    }

    private fun loadFromResources() {
        val osName = System.getProperty("os.name").lowercase()
        val archName = System.getProperty("os.arch")

        val libraryName = when {
            osName.contains("mac") || osName.contains("darwin") -> "libcbmpc-kotlin-jni.dylib"
            osName.contains("linux") -> "libcbmpc-kotlin-jni.so"
            osName.contains("windows") -> "cbmpc-kotlin-jni.dll"
            else -> throw UnsatisfiedLinkError("Unsupported OS: $osName")
        }

        val resourcePath = "/$libraryName"
        val inputStream: InputStream = NativeLibrary::class.java.getResourceAsStream(resourcePath)
            ?: throw UnsatisfiedLinkError("Native library not found in resources: $resourcePath")

        try {
            // Create temporary file
            val tempFile = File.createTempFile("cbmpc-kotlin-jni", when {
                osName.contains("mac") || osName.contains("darwin") -> ".dylib"
                osName.contains("linux") -> ".so"
                osName.contains("windows") -> ".dll"
                else -> ".lib"
            })

            tempFile.deleteOnExit()

            // Copy library to temp file
            FileOutputStream(tempFile).use { output ->
                inputStream.use { input ->
                    input.copyTo(output)
                }
            }

            // Load the library
            System.load(tempFile.absolutePath)
            isLoaded = true
        } catch (e: Exception) {
            throw UnsatisfiedLinkError("Failed to load native library: ${e.message}")
        }
    }

    fun isLoaded(): Boolean = isLoaded
}