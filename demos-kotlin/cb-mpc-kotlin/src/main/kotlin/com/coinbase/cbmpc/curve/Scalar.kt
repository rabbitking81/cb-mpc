package com.coinbase.cbmpc.curve

import java.security.SecureRandom
import java.util.*

/**
 * Represents a scalar value for elliptic curve operations
 */
class Scalar(val bytes: ByteArray) {

    init {
        require(bytes.isNotEmpty()) { "Scalar cannot be empty" }
    }

    /**
     * Create a scalar from hex string
     */
    constructor(hex: String) : this(hex.chunked(2).map { it.toInt(16).toByte() }.toByteArray())

    /**
     * Create a random scalar of specified size
     */
    constructor(size: Int) : this(ByteArray(size).also { SecureRandom().nextBytes(it) })

    /**
     * Get the size of this scalar in bytes
     */
    val size: Int get() = bytes.size

    /**
     * Convert to hex string
     */
    fun toHex(): String = bytes.joinToString("") { "%02x".format(it) }

    /**
     * Create a copy of this scalar
     */
    fun copy(): Scalar = Scalar(bytes.clone())

    /**
     * Clear the underlying bytes (for security)
     */
    fun clear() {
        bytes.fill(0)
    }

    /**
     * Check if this scalar is zero
     */
    fun isZero(): Boolean = bytes.all { it == 0.toByte() }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Scalar) return false
        return bytes.contentEquals(other.bytes)
    }

    override fun hashCode(): Int {
        return bytes.contentHashCode()
    }

    override fun toString(): String {
        return "Scalar(${toHex()})"
    }

    companion object {
        /**
         * Create a zero scalar of specified size
         */
        fun zero(size: Int): Scalar = Scalar(ByteArray(size))

        /**
         * Create a scalar with value 1
         */
        fun one(size: Int): Scalar {
            val bytes = ByteArray(size)
            bytes[bytes.size - 1] = 1
            return Scalar(bytes)
        }

        /**
         * Create a random scalar of specified size
         */
        fun random(size: Int): Scalar = Scalar(size)
    }
}