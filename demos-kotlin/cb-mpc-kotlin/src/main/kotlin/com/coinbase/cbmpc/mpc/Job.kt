package com.coinbase.cbmpc.mpc

import com.coinbase.cbmpc.native.CBMPCNative
import com.coinbase.cbmpc.transport.Messenger
import java.io.Closeable

/**
 * Base class for MPC job contexts
 */
abstract class Job : Closeable {
    internal var nativeRef: Long = 0
        protected set

    protected var messenger: Messenger? = null
    var partyIndex: Int = -1
        protected set
    var partyNames: Array<String> = emptyArray()
        protected set

    protected var closed = false

    override fun close() {
        if (!closed && nativeRef != 0L) {
            freeNativeJob()
            closed = true
        }
    }

    protected abstract fun freeNativeJob()

    fun isClosed(): Boolean = closed

    protected fun ensureNotClosed() {
        if (closed) {
            throw IllegalStateException("Job has been closed")
        }
    }

    /**
     * Set the messenger for network communication
     */
    fun setMessenger(messenger: Messenger) {
        ensureNotClosed()
        this.messenger = messenger
        setNativeMessenger(messenger.nativeRef)
    }

    protected abstract fun setNativeMessenger(messengerRef: Long)

    /**
     * Get the party name for the given index
     */
    fun getPartyName(index: Int): String {
        require(index in partyNames.indices) { "Invalid party index: $index" }
        return partyNames[index]
    }

    /**
     * Get the current party name
     */
    fun getCurrentPartyName(): String = getPartyName(partyIndex)

    /**
     * Get the number of parties
     */
    fun getPartyCount(): Int = partyNames.size
}

/**
 * Two-party MPC job context
 */
class Job2P(
    partyIndex: Int,
    partyNames: Array<String>
) : Job() {

    init {
        require(partyNames.size == 2) { "Job2P requires exactly 2 parties" }
        require(partyIndex in 0..1) { "Party index must be 0 or 1 for Job2P" }

        this.partyIndex = partyIndex
        this.partyNames = partyNames.clone()

        nativeRef = CBMPCNative.createJob2P(partyIndex, partyNames)
        if (nativeRef == 0L) {
            throw IllegalStateException("Failed to create Job2P")
        }
    }

    override fun freeNativeJob() {
        CBMPCNative.freeJob2P(nativeRef)
        nativeRef = 0L
    }

    override fun setNativeMessenger(messengerRef: Long) {
        CBMPCNative.setJobMessenger(nativeRef, messengerRef)
    }

    /**
     * Get the other party's index (0 -> 1, 1 -> 0)
     */
    fun getOtherPartyIndex(): Int = 1 - partyIndex

    /**
     * Get the other party's name
     */
    fun getOtherPartyName(): String = getPartyName(getOtherPartyIndex())
}

/**
 * Multi-party MPC job context
 */
class JobMP(
    partyIndex: Int,
    partyNames: Array<String>
) : Job() {

    init {
        require(partyNames.size >= 2) { "JobMP requires at least 2 parties" }
        require(partyIndex in partyNames.indices) { "Invalid party index for JobMP" }

        this.partyIndex = partyIndex
        this.partyNames = partyNames.clone()

        nativeRef = CBMPCNative.createJobMP(partyIndex, partyNames)
        if (nativeRef == 0L) {
            throw IllegalStateException("Failed to create JobMP")
        }
    }

    override fun freeNativeJob() {
        CBMPCNative.freeJobMP(nativeRef)
        nativeRef = 0L
    }

    override fun setNativeMessenger(messengerRef: Long) {
        CBMPCNative.setJobMPMessenger(nativeRef, messengerRef)
    }

    /**
     * Get all other party indices
     */
    fun getOtherPartyIndices(): IntArray {
        return (partyNames.indices - partyIndex).toIntArray()
    }

    /**
     * Get all other party names
     */
    fun getOtherPartyNames(): Array<String> {
        return getOtherPartyIndices().map { getPartyName(it) }.toTypedArray()
    }
}