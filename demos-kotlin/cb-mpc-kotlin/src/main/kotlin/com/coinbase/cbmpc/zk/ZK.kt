package com.coinbase.cbmpc.zk

import com.coinbase.cbmpc.curve.ECCPoint
import com.coinbase.cbmpc.curve.Scalar
import com.coinbase.cbmpc.native.ZKNative
import kotlinx.coroutines.*

/**
 * Zero-Knowledge proof implementations
 */
object ZK {

    /**
     * Universal Composable Discrete Logarithm (UCDL) proof request
     */
    data class UCDLProveRequest(
        val publicKey: ECCPoint,
        val witness: Scalar,
        val sessionId: ByteArray,
        val auxiliary: Long = 0L
    ) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is UCDLProveRequest) return false
            return publicKey == other.publicKey &&
                    witness == other.witness &&
                    sessionId.contentEquals(other.sessionId) &&
                    auxiliary == other.auxiliary
        }

        override fun hashCode(): Int {
            var result = publicKey.hashCode()
            result = 31 * result + witness.hashCode()
            result = 31 * result + sessionId.contentHashCode()
            result = 31 * result + auxiliary.hashCode()
            return result
        }
    }

    /**
     * UCDL proof response
     */
    data class UCDLProveResponse(
        val proof: ByteArray
    ) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is UCDLProveResponse) return false
            return proof.contentEquals(other.proof)
        }

        override fun hashCode(): Int = proof.contentHashCode()
    }

    /**
     * UCDL verification request
     */
    data class UCDLVerifyRequest(
        val publicKey: ECCPoint,
        val proof: ByteArray,
        val sessionId: ByteArray,
        val auxiliary: Long = 0L
    ) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is UCDLVerifyRequest) return false
            return publicKey == other.publicKey &&
                    proof.contentEquals(other.proof) &&
                    sessionId.contentEquals(other.sessionId) &&
                    auxiliary == other.auxiliary
        }

        override fun hashCode(): Int {
            var result = publicKey.hashCode()
            result = 31 * result + proof.contentHashCode()
            result = 31 * result + sessionId.contentHashCode()
            result = 31 * result + auxiliary.hashCode()
            return result
        }
    }

    /**
     * UCDL verification response
     */
    data class UCDLVerifyResponse(
        val valid: Boolean
    )

    /**
     * Generate a UCDL proof
     */
    suspend fun ucldProve(request: UCDLProveRequest): UCDLProveResponse {
        return withContext(Dispatchers.Default) {
            request.publicKey.ensureNotClosed()

            val proof = ZKNative.zkUCDLProve(
                request.publicKey.nativeRef,
                request.witness.bytes,
                request.sessionId,
                request.auxiliary
            )

            UCDLProveResponse(proof)
        }
    }

    /**
     * Verify a UCDL proof
     */
    suspend fun ucldVerify(request: UCDLVerifyRequest): UCDLVerifyResponse {
        return withContext(Dispatchers.Default) {
            request.publicKey.ensureNotClosed()

            val valid = ZKNative.zkUCDLVerify(
                request.publicKey.nativeRef,
                request.proof,
                request.sessionId,
                request.auxiliary
            )

            UCDLVerifyResponse(valid)
        }
    }

    /**
     * Diffie-Hellman proof request
     */
    data class DHProveRequest(
        val g1: ECCPoint,
        val h1: ECCPoint,
        val g2: ECCPoint,
        val h2: ECCPoint,
        val witness: Scalar,
        val sessionId: ByteArray
    ) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is DHProveRequest) return false
            return g1 == other.g1 && h1 == other.h1 && g2 == other.g2 && h2 == other.h2 &&
                    witness == other.witness && sessionId.contentEquals(other.sessionId)
        }

        override fun hashCode(): Int {
            var result = g1.hashCode()
            result = 31 * result + h1.hashCode()
            result = 31 * result + g2.hashCode()
            result = 31 * result + h2.hashCode()
            result = 31 * result + witness.hashCode()
            result = 31 * result + sessionId.contentHashCode()
            return result
        }
    }

    /**
     * DH proof response
     */
    data class DHProveResponse(
        val proof: ByteArray
    ) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is DHProveResponse) return false
            return proof.contentEquals(other.proof)
        }

        override fun hashCode(): Int = proof.contentHashCode()
    }

    /**
     * DH verification request
     */
    data class DHVerifyRequest(
        val g1: ECCPoint,
        val h1: ECCPoint,
        val g2: ECCPoint,
        val h2: ECCPoint,
        val proof: ByteArray,
        val sessionId: ByteArray
    ) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is DHVerifyRequest) return false
            return g1 == other.g1 && h1 == other.h1 && g2 == other.g2 && h2 == other.h2 &&
                    proof.contentEquals(other.proof) && sessionId.contentEquals(other.sessionId)
        }

        override fun hashCode(): Int {
            var result = g1.hashCode()
            result = 31 * result + h1.hashCode()
            result = 31 * result + g2.hashCode()
            result = 31 * result + h2.hashCode()
            result = 31 * result + proof.contentHashCode()
            result = 31 * result + sessionId.contentHashCode()
            return result
        }
    }

    /**
     * DH verification response
     */
    data class DHVerifyResponse(
        val valid: Boolean
    )

    /**
     * Generate a Diffie-Hellman proof
     */
    suspend fun dhProve(request: DHProveRequest): DHProveResponse {
        return withContext(Dispatchers.Default) {
            request.g1.ensureNotClosed()
            request.h1.ensureNotClosed()
            request.g2.ensureNotClosed()
            request.h2.ensureNotClosed()

            val proof = ZKNative.zkDHProve(
                request.g1.nativeRef,
                request.h1.nativeRef,
                request.g2.nativeRef,
                request.h2.nativeRef,
                request.witness.bytes,
                request.sessionId
            )

            DHProveResponse(proof)
        }
    }

    /**
     * Verify a Diffie-Hellman proof
     */
    suspend fun dhVerify(request: DHVerifyRequest): DHVerifyResponse {
        return withContext(Dispatchers.Default) {
            request.g1.ensureNotClosed()
            request.h1.ensureNotClosed()
            request.g2.ensureNotClosed()
            request.h2.ensureNotClosed()

            val valid = ZKNative.zkDHVerify(
                request.g1.nativeRef,
                request.h1.nativeRef,
                request.g2.nativeRef,
                request.h2.nativeRef,
                request.proof,
                request.sessionId
            )

            DHVerifyResponse(valid)
        }
    }

    /**
     * Schnorr proof request
     */
    data class SchnorrProveRequest(
        val publicKey: ECCPoint,
        val privateKey: Scalar,
        val message: ByteArray,
        val sessionId: ByteArray
    ) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is SchnorrProveRequest) return false
            return publicKey == other.publicKey && privateKey == other.privateKey &&
                    message.contentEquals(other.message) && sessionId.contentEquals(other.sessionId)
        }

        override fun hashCode(): Int {
            var result = publicKey.hashCode()
            result = 31 * result + privateKey.hashCode()
            result = 31 * result + message.contentHashCode()
            result = 31 * result + sessionId.contentHashCode()
            return result
        }
    }

    /**
     * Schnorr proof response
     */
    data class SchnorrProveResponse(
        val proof: ByteArray
    ) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is SchnorrProveResponse) return false
            return proof.contentEquals(other.proof)
        }

        override fun hashCode(): Int = proof.contentHashCode()
    }

    /**
     * Schnorr verification request
     */
    data class SchnorrVerifyRequest(
        val publicKey: ECCPoint,
        val proof: ByteArray,
        val message: ByteArray,
        val sessionId: ByteArray
    ) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is SchnorrVerifyRequest) return false
            return publicKey == other.publicKey && proof.contentEquals(other.proof) &&
                    message.contentEquals(other.message) && sessionId.contentEquals(other.sessionId)
        }

        override fun hashCode(): Int {
            var result = publicKey.hashCode()
            result = 31 * result + proof.contentHashCode()
            result = 31 * result + message.contentHashCode()
            result = 31 * result + sessionId.contentHashCode()
            return result
        }
    }

    /**
     * Schnorr verification response
     */
    data class SchnorrVerifyResponse(
        val valid: Boolean
    )

    /**
     * Generate a Schnorr proof
     */
    suspend fun schnorrProve(request: SchnorrProveRequest): SchnorrProveResponse {
        return withContext(Dispatchers.Default) {
            request.publicKey.ensureNotClosed()

            val proof = ZKNative.zkSchnorrProve(
                request.publicKey.nativeRef,
                request.privateKey.bytes,
                request.message,
                request.sessionId
            )

            SchnorrProveResponse(proof)
        }
    }

    /**
     * Verify a Schnorr proof
     */
    suspend fun schnorrVerify(request: SchnorrVerifyRequest): SchnorrVerifyResponse {
        return withContext(Dispatchers.Default) {
            request.publicKey.ensureNotClosed()

            val valid = ZKNative.zkSchnorrVerify(
                request.publicKey.nativeRef,
                request.proof,
                request.message,
                request.sessionId
            )

            SchnorrVerifyResponse(valid)
        }
    }
}