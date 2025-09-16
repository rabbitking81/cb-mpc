package com.coinbase.cbmpc.native

/**
 * Native bindings for MPC protocol operations
 */
object MPCNative {

    init {
        NativeLibrary.load()
    }

    // ECDSA 2PC operations
    external fun ecdsa2PCKeyGen(jobRef: Long, curveCode: Int): Long // returns keyRef
    external fun ecdsa2PCRefresh(jobRef: Long, keyRef: Long): Long // returns newKeyRef
    external fun ecdsa2PCSign(
        jobRef: Long,
        sessionId: ByteArray,
        keyRef: Long,
        messages: Array<ByteArray>
    ): Array<ByteArray>
    external fun ecdsa2PCFreeKey(keyRef: Long)

    // ECDSA 2PC key info
    external fun ecdsa2PCGetRoleIndex(keyRef: Long): Int
    external fun ecdsa2PCGetPublicKey(keyRef: Long): Long // returns pointRef
    external fun ecdsa2PCGetXShare(keyRef: Long): ByteArray
    external fun ecdsa2PCGetCurveCode(keyRef: Long): Int

    // ECDSA MPC operations
    external fun ecdsaMPKeyGen(jobRef: Long, curveCode: Int, threshold: Int): Long
    external fun ecdsaMPSign(
        jobRef: Long,
        sessionId: ByteArray,
        keyRef: Long,
        messages: Array<ByteArray>
    ): Array<ByteArray>
    external fun ecdsaMPFreeKey(keyRef: Long)

    // ECDSA MPC key info
    external fun ecdsaMPGetPublicKey(keyRef: Long): Long
    external fun ecdsaMPGetThreshold(keyRef: Long): Int
    external fun ecdsaMPGetPartyCount(keyRef: Long): Int

    // EC-DKG operations
    external fun ecKeyMPKeyGen(jobRef: Long, curveCode: Int, threshold: Int): Long
    external fun ecKeyMPRefresh(jobRef: Long, keyRef: Long): Long
    external fun ecKeyMPFreeKey(keyRef: Long)

    // EC-DKG key info
    external fun ecKeyMPGetPublicKey(keyRef: Long): Long
    external fun ecKeyMPGetXShare(keyRef: Long): ByteArray
    external fun ecKeyMPGetThreshold(keyRef: Long): Int

    // HD MPC operations (2-party only)
    external fun hdEcdsa2PCKeyGen(jobRef: Long, curveCode: Int): Long
    external fun hdEcdsa2PCDerive(keyRef: Long, derivationPath: IntArray): Long
    external fun hdEcdsa2PCSign(
        jobRef: Long,
        sessionId: ByteArray,
        keyRef: Long,
        messages: Array<ByteArray>
    ): Array<ByteArray>
    external fun hdEcdsa2PCFreeKey(keyRef: Long)

    // Schnorr 2PC operations
    external fun schnorr2PCKeyGen(jobRef: Long, curveCode: Int): Long
    external fun schnorr2PCSign(
        jobRef: Long,
        sessionId: ByteArray,
        keyRef: Long,
        messages: Array<ByteArray>
    ): Array<ByteArray>
    external fun schnorr2PCFreeKey(keyRef: Long)

    // Schnorr MPC operations
    external fun schnorrMPKeyGen(jobRef: Long, curveCode: Int, threshold: Int): Long
    external fun schnorrMPSign(
        jobRef: Long,
        sessionId: ByteArray,
        keyRef: Long,
        messages: Array<ByteArray>
    ): Array<ByteArray>
    external fun schnorrMPFreeKey(keyRef: Long)

    // EdDSA operations
    external fun eddsaMPKeyGen(jobRef: Long, threshold: Int): Long
    external fun eddsaMPSign(
        jobRef: Long,
        sessionId: ByteArray,
        keyRef: Long,
        messages: Array<ByteArray>
    ): Array<ByteArray>
    external fun eddsaMPFreeKey(keyRef: Long)

    // Publicly Verifiable Encryption (PVE)
    external fun pveKeyGen(curveCode: Int): Long // returns keyRef
    external fun pveEncrypt(keyRef: Long, plaintext: ByteArray): ByteArray
    external fun pveDecrypt(keyRef: Long, ciphertext: ByteArray): ByteArray
    external fun pveFreeKey(keyRef: Long)

    // Access structure operations
    external fun createAccessStructure(threshold: Int, partyCount: Int): Long
    external fun freeAccessStructure(accessStructRef: Long)
    external fun accessStructureIsQualified(accessStructRef: Long, partyIndices: IntArray): Boolean
}