package com.coinbase.cbmpc.mpc

import com.coinbase.cbmpc.curve.Curve
import com.coinbase.cbmpc.curve.ECCPoint
import com.coinbase.cbmpc.curve.Scalar
import com.coinbase.cbmpc.native.MPCNative
import kotlinx.coroutines.*
import java.io.Closeable

/**
 * ECDSA 2-party computation implementation
 */
object ECDSA2PC {

    /**
     * Request for ECDSA 2PC key generation
     */
    data class KeyGenRequest(
        val curve: Curve
    )

    /**
     * Response from ECDSA 2PC key generation
     */
    data class KeyGenResponse(
        val keyShare: KeyShare
    )

    /**
     * Request for ECDSA 2PC signing
     */
    data class SignRequest(
        val sessionId: ByteArray,
        val keyShare: KeyShare,
        val message: ByteArray
    ) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is SignRequest) return false
            return sessionId.contentEquals(other.sessionId) &&
                    keyShare == other.keyShare &&
                    message.contentEquals(other.message)
        }

        override fun hashCode(): Int {
            var result = sessionId.contentHashCode()
            result = 31 * result + keyShare.hashCode()
            result = 31 * result + message.contentHashCode()
            return result
        }
    }

    /**
     * Response from ECDSA 2PC signing
     */
    data class SignResponse(
        val signature: ByteArray
    ) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is SignResponse) return false
            return signature.contentEquals(other.signature)
        }

        override fun hashCode(): Int = signature.contentHashCode()
    }

    /**
     * Request for ECDSA 2PC key refresh
     */
    data class RefreshRequest(
        val keyShare: KeyShare
    )

    /**
     * Response from ECDSA 2PC key refresh
     */
    data class RefreshResponse(
        val newKeyShare: KeyShare
    )

    /**
     * Perform distributed key generation
     */
    suspend fun keyGen(job: Job2P, request: KeyGenRequest): KeyGenResponse {
        return withContext(Dispatchers.Default) {
            job.ensureNotClosed()
            request.curve.use { curve ->
                val keyRef = MPCNative.ecdsa2PCKeyGen(job.nativeRef, curve.getCurveCode())
                if (keyRef == 0L) {
                    throw RuntimeException("ECDSA 2PC key generation failed")
                }
                KeyGenResponse(KeyShare(keyRef, curve))
            }
        }
    }

    /**
     * Perform collaborative signing
     */
    suspend fun sign(job: Job2P, request: SignRequest): SignResponse {
        return withContext(Dispatchers.Default) {
            job.ensureNotClosed()
            request.keyShare.ensureNotClosed()

            val signatures = MPCNative.ecdsa2PCSign(
                job.nativeRef,
                request.sessionId,
                request.keyShare.nativeRef,
                arrayOf(request.message)
            )

            if (signatures.isEmpty()) {
                throw RuntimeException("ECDSA 2PC signing failed - no signature produced")
            }

            SignResponse(signatures[0])
        }
    }

    /**
     * Refresh (re-share) an existing key
     */
    suspend fun refresh(job: Job2P, request: RefreshRequest): RefreshResponse {
        return withContext(Dispatchers.Default) {
            job.ensureNotClosed()
            request.keyShare.ensureNotClosed()

            val newKeyRef = MPCNative.ecdsa2PCRefresh(job.nativeRef, request.keyShare.nativeRef)
            if (newKeyRef == 0L) {
                throw RuntimeException("ECDSA 2PC refresh failed")
            }

            RefreshResponse(KeyShare(newKeyRef, request.keyShare.curve))
        }
    }

    /**
     * ECDSA 2PC key share
     */
    class KeyShare internal constructor(
        internal val nativeRef: Long,
        internal val curve: Curve
    ) : Closeable {

        private var closed = false

        override fun close() {
            if (!closed && nativeRef != 0L) {
                MPCNative.ecdsa2PCFreeKey(nativeRef)
                closed = true
            }
        }

        fun isClosed(): Boolean = closed

        internal fun ensureNotClosed() {
            if (closed) {
                throw IllegalStateException("KeyShare has been closed")
            }
            if (curve.isClosed()) {
                throw IllegalStateException("Associated curve has been closed")
            }
        }

        /**
         * Get the role index (0 or 1) for this party
         */
        fun getRoleIndex(): Int {
            ensureNotClosed()
            val index = MPCNative.ecdsa2PCGetRoleIndex(nativeRef)
            if (index < 0) {
                throw RuntimeException("Failed to get role index")
            }
            return index
        }

        /**
         * Get the public key Q = x * G
         */
        fun getPublicKey(): ECCPoint {
            ensureNotClosed()
            val pointRef = MPCNative.ecdsa2PCGetPublicKey(nativeRef)
            if (pointRef == 0L) {
                throw RuntimeException("Failed to get public key")
            }
            return ECCPoint(pointRef, curve)
        }

        /**
         * Get the secret share x_i
         */
        fun getXShare(): Scalar {
            ensureNotClosed()
            val bytes = MPCNative.ecdsa2PCGetXShare(nativeRef)
            return Scalar(bytes)
        }

        /**
         * Get the curve code for this key
         */
        fun getCurveCode(): Int {
            ensureNotClosed()
            return MPCNative.ecdsa2PCGetCurveCode(nativeRef)
        }

        override fun toString(): String {
            if (closed) return "KeyShare(closed)"
            return try {
                "KeyShare(role=${getRoleIndex()}, curve=${curve.getName()})"
            } catch (e: Exception) {
                "KeyShare(error: ${e.message})"
            }
        }
    }
}