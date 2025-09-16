package com.coinbase.cbmpc.native

/**
 * Native bindings for elliptic curve operations
 */
object CurveNative {

    init {
        NativeLibrary.load()
    }

    // Curve management
    external fun createCurve(curveType: Int): Long
    external fun freeCurve(curveRef: Long)
    external fun getCurveName(curveRef: Long): String
    external fun getCurveCode(curveRef: Long): Int
    external fun getFieldSize(curveRef: Long): Int

    // Key generation
    external fun generateKeyPair(curveRef: Long): Pair<ByteArray, Long> // (privateKey, publicKeyRef)
    external fun derivePublicKey(curveRef: Long, privateKey: ByteArray): Long

    // Point operations
    external fun createPoint(curveRef: Long): Long
    external fun freePoint(pointRef: Long)
    external fun pointFromBytes(curveRef: Long, data: ByteArray): Long
    external fun pointToBytes(pointRef: Long, compressed: Boolean): ByteArray
    external fun pointAdd(pointRef1: Long, pointRef2: Long): Long
    external fun pointMultiply(pointRef: Long, scalar: ByteArray): Long
    external fun pointEqual(pointRef1: Long, pointRef2: Long): Boolean
    external fun pointIsOnCurve(pointRef: Long): Boolean

    // Scalar operations
    external fun createScalar(curveRef: Long): Long
    external fun freeScalar(scalarRef: Long)
    external fun scalarFromBytes(curveRef: Long, data: ByteArray): Long
    external fun scalarToBytes(scalarRef: Long): ByteArray
    external fun scalarAdd(scalarRef1: Long, scalarRef2: Long): Long
    external fun scalarMultiply(scalarRef1: Long, scalarRef2: Long): Long
    external fun scalarInvert(scalarRef: Long): Long
    external fun scalarRandom(curveRef: Long): Long

    // Hash operations
    external fun hashToScalar(curveRef: Long, data: ByteArray): Long
    external fun hashToPoint(curveRef: Long, data: ByteArray): Long

    // Constants
    const val CURVE_SECP256K1 = 714  // NID_secp256k1
    const val CURVE_P256 = 415       // NID_X9_62_prime256v1
    const val CURVE_ED25519 = 1087   // NID_ED25519
}