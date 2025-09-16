package com.coinbase.cbmpc.native

/**
 * Native bindings for Zero-Knowledge proof operations
 */
object ZKNative {

    init {
        NativeLibrary.load()
    }

    // Universal Composable Discrete Logarithm (UCDL) proofs
    external fun zkUCDLProve(
        publicKeyRef: Long,
        witness: ByteArray,
        sessionId: ByteArray,
        auxiliary: Long
    ): ByteArray

    external fun zkUCDLVerify(
        publicKeyRef: Long,
        proof: ByteArray,
        sessionId: ByteArray,
        auxiliary: Long
    ): Boolean

    // Diffie-Hellman proofs
    external fun zkDHProve(
        g1Ref: Long,
        h1Ref: Long,
        g2Ref: Long,
        h2Ref: Long,
        witness: ByteArray,
        sessionId: ByteArray
    ): ByteArray

    external fun zkDHVerify(
        g1Ref: Long,
        h1Ref: Long,
        g2Ref: Long,
        h2Ref: Long,
        proof: ByteArray,
        sessionId: ByteArray
    ): Boolean

    // Range proofs
    external fun zkRangeProve(
        commitment: ByteArray,
        value: ByteArray,
        randomness: ByteArray,
        minValue: Long,
        maxValue: Long,
        sessionId: ByteArray
    ): ByteArray

    external fun zkRangeVerify(
        commitment: ByteArray,
        proof: ByteArray,
        minValue: Long,
        maxValue: Long,
        sessionId: ByteArray
    ): Boolean

    // Schnorr proofs
    external fun zkSchnorrProve(
        publicKeyRef: Long,
        privateKey: ByteArray,
        message: ByteArray,
        sessionId: ByteArray
    ): ByteArray

    external fun zkSchnorrVerify(
        publicKeyRef: Long,
        proof: ByteArray,
        message: ByteArray,
        sessionId: ByteArray
    ): Boolean

    // Chaum-Pedersen proofs
    external fun zkChaumPedersenProve(
        g1Ref: Long,
        h1Ref: Long,
        g2Ref: Long,
        h2Ref: Long,
        witness: ByteArray,
        sessionId: ByteArray
    ): ByteArray

    external fun zkChaumPedersenVerify(
        g1Ref: Long,
        h1Ref: Long,
        g2Ref: Long,
        h2Ref: Long,
        proof: ByteArray,
        sessionId: ByteArray
    ): Boolean

    // Commitment proofs
    external fun zkCommitmentProve(
        commitment: ByteArray,
        value: ByteArray,
        randomness: ByteArray,
        sessionId: ByteArray
    ): ByteArray

    external fun zkCommitmentVerify(
        commitment: ByteArray,
        proof: ByteArray,
        sessionId: ByteArray
    ): Boolean

    // Encryption proofs
    external fun zkEncryptionProve(
        ciphertext: ByteArray,
        plaintext: ByteArray,
        randomness: ByteArray,
        publicKeyRef: Long,
        sessionId: ByteArray
    ): ByteArray

    external fun zkEncryptionVerify(
        ciphertext: ByteArray,
        proof: ByteArray,
        publicKeyRef: Long,
        sessionId: ByteArray
    ): Boolean

    // Composite proofs
    external fun zkCompositeProve(
        proofComponents: Array<ByteArray>,
        witnesses: Array<ByteArray>,
        sessionId: ByteArray
    ): ByteArray

    external fun zkCompositeVerify(
        proofComponents: Array<ByteArray>,
        proof: ByteArray,
        sessionId: ByteArray
    ): Boolean
}