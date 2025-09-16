package com.coinbase.cbmpc.native

/**
 * Core native bindings for CB-MPC library
 */
object CBMPCNative {

    init {
        NativeLibrary.load()
    }

    // Memory management
    external fun allocateMemory(size: Int): Long
    external fun freeMemory(ptr: Long)
    external fun copyMemory(src: ByteArray, dst: Long, size: Int)
    external fun readMemory(ptr: Long, size: Int): ByteArray

    // Network job management
    external fun createJob2P(partyIndex: Int, partyNames: Array<String>): Long
    external fun freeJob2P(jobRef: Long)
    external fun setJobMessenger(jobRef: Long, messengerRef: Long)

    // Multi-party job management
    external fun createJobMP(partyIndex: Int, partyNames: Array<String>): Long
    external fun freeJobMP(jobRef: Long)
    external fun setJobMPMessenger(jobRef: Long, messengerRef: Long)

    // Error handling
    external fun getLastErrorMessage(): String
    external fun clearLastError()
}