package com.coinbase.cbmpc.curve

import com.coinbase.cbmpc.native.CurveNative
import java.io.Closeable

/**
 * Represents a point on an elliptic curve
 */
class ECCPoint internal constructor(
    internal val nativeRef: Long,
    private val curve: Curve
) : Closeable {

    init {
        if (nativeRef == 0L) {
            throw IllegalArgumentException("Invalid native reference")
        }
    }

    private var closed = false

    override fun close() {
        if (!closed && nativeRef != 0L) {
            CurveNative.freePoint(nativeRef)
            closed = true
        }
    }

    fun isClosed(): Boolean = closed

    private fun ensureNotClosed() {
        if (closed) {
            throw IllegalStateException("ECCPoint has been closed")
        }
        if (curve.isClosed()) {
            throw IllegalStateException("Associated curve has been closed")
        }
    }

    /**
     * Convert point to bytes
     */
    fun toBytes(compressed: Boolean = true): ByteArray {
        ensureNotClosed()
        return CurveNative.pointToBytes(nativeRef, compressed)
    }

    /**
     * Add this point with another point
     */
    fun add(other: ECCPoint): ECCPoint {
        ensureNotClosed()
        other.ensureNotClosed()
        val resultRef = CurveNative.pointAdd(nativeRef, other.nativeRef)
        if (resultRef == 0L) {
            throw ArithmeticException("Point addition failed")
        }
        return ECCPoint(resultRef, curve)
    }

    /**
     * Multiply this point by a scalar
     */
    fun multiply(scalar: Scalar): ECCPoint {
        ensureNotClosed()
        val resultRef = CurveNative.pointMultiply(nativeRef, scalar.bytes)
        if (resultRef == 0L) {
            throw ArithmeticException("Point multiplication failed")
        }
        return ECCPoint(resultRef, curve)
    }

    /**
     * Check if this point equals another point
     */
    fun equals(other: ECCPoint): Boolean {
        if (closed || other.closed) return false
        return CurveNative.pointEqual(nativeRef, other.nativeRef)
    }

    /**
     * Check if this point is on the curve
     */
    fun isOnCurve(): Boolean {
        ensureNotClosed()
        return CurveNative.pointIsOnCurve(nativeRef)
    }

    /**
     * Get a copy of this point
     */
    fun copy(): ECCPoint {
        ensureNotClosed()
        return curve.pointFromBytes(toBytes(false))
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ECCPoint) return false
        return equals(other)
    }

    override fun hashCode(): Int {
        if (closed) return 0
        return toBytes(true).contentHashCode()
    }

    override fun toString(): String {
        if (closed) return "ECCPoint(closed)"
        return "ECCPoint(${toBytes(true).joinToString("") { "%02x".format(it) }})"
    }
}