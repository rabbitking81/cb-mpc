package com.coinbase.cbmpc.curve

import com.coinbase.cbmpc.native.CurveNative
import java.io.Closeable

/**
 * Represents an elliptic curve for cryptographic operations
 */
abstract class Curve : Closeable {
    internal var nativeRef: Long = 0
        private set

    protected fun initialize(curveType: Int) {
        nativeRef = CurveNative.createCurve(curveType)
        if (nativeRef == 0L) {
            throw IllegalStateException("Failed to initialize curve")
        }
    }

    override fun close() {
        if (nativeRef != 0L) {
            CurveNative.freeCurve(nativeRef)
            nativeRef = 0L
        }
    }

    fun isClosed(): Boolean = nativeRef == 0L

    private fun ensureNotClosed() {
        if (isClosed()) {
            throw IllegalStateException("Curve has been closed")
        }
    }

    /**
     * Get the curve name
     */
    fun getName(): String {
        ensureNotClosed()
        return CurveNative.getCurveName(nativeRef)
    }

    /**
     * Get the OpenSSL NID curve code
     */
    fun getCurveCode(): Int {
        ensureNotClosed()
        return CurveNative.getCurveCode(nativeRef)
    }

    /**
     * Get the field size in bytes
     */
    fun getFieldSize(): Int {
        ensureNotClosed()
        return CurveNative.getFieldSize(nativeRef)
    }

    /**
     * Generate a random key pair
     */
    fun generateKeyPair(): KeyPair {
        ensureNotClosed()
        val (privateKey, publicKeyRef) = CurveNative.generateKeyPair(nativeRef)
        val publicKey = ECCPoint(publicKeyRef, this)
        return KeyPair(Scalar(privateKey), publicKey)
    }

    /**
     * Derive public key from private key
     */
    fun derivePublicKey(privateKey: Scalar): ECCPoint {
        ensureNotClosed()
        val publicKeyRef = CurveNative.derivePublicKey(nativeRef, privateKey.bytes)
        return ECCPoint(publicKeyRef, this)
    }

    /**
     * Create a point from bytes
     */
    fun pointFromBytes(data: ByteArray): ECCPoint {
        ensureNotClosed()
        val pointRef = CurveNative.pointFromBytes(nativeRef, data)
        if (pointRef == 0L) {
            throw IllegalArgumentException("Invalid point data")
        }
        return ECCPoint(pointRef, this)
    }

    /**
     * Create a scalar from bytes
     */
    fun scalarFromBytes(data: ByteArray): Scalar {
        ensureNotClosed()
        return Scalar(data)
    }

    /**
     * Generate a random scalar
     */
    fun randomScalar(): Scalar {
        ensureNotClosed()
        val scalarRef = CurveNative.scalarRandom(nativeRef)
        val bytes = CurveNative.scalarToBytes(scalarRef)
        CurveNative.freeScalar(scalarRef)
        return Scalar(bytes)
    }

    /**
     * Hash data to scalar
     */
    fun hashToScalar(data: ByteArray): Scalar {
        ensureNotClosed()
        val scalarRef = CurveNative.hashToScalar(nativeRef, data)
        val bytes = CurveNative.scalarToBytes(scalarRef)
        CurveNative.freeScalar(scalarRef)
        return Scalar(bytes)
    }

    /**
     * Hash data to point
     */
    fun hashToPoint(data: ByteArray): ECCPoint {
        ensureNotClosed()
        val pointRef = CurveNative.hashToPoint(nativeRef, data)
        if (pointRef == 0L) {
            throw IllegalArgumentException("Failed to hash to point")
        }
        return ECCPoint(pointRef, this)
    }

    override fun toString(): String = getName()

    companion object {
        /**
         * Create a secp256k1 curve
         */
        fun secp256k1(): Curve = Secp256k1Curve()

        /**
         * Create a P-256 curve
         */
        fun p256(): Curve = P256Curve()

        /**
         * Create an Ed25519 curve
         */
        fun ed25519(): Curve = Ed25519Curve()
    }
}

/**
 * secp256k1 curve implementation
 */
class Secp256k1Curve : Curve() {
    init {
        initialize(CurveNative.CURVE_SECP256K1)
    }
}

/**
 * P-256 curve implementation
 */
class P256Curve : Curve() {
    init {
        initialize(CurveNative.CURVE_P256)
    }
}

/**
 * Ed25519 curve implementation
 */
class Ed25519Curve : Curve() {
    init {
        initialize(CurveNative.CURVE_ED25519)
    }
}

/**
 * Key pair containing private and public key
 */
data class KeyPair(
    val privateKey: Scalar,
    val publicKey: ECCPoint
) : Closeable {
    override fun close() {
        publicKey.close()
    }
}