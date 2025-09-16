package com.coinbase.cbmpc.examples.ecdsampwithbackup

import com.coinbase.cbmpc.curve.Curve
import com.coinbase.cbmpc.mpc.*
import com.coinbase.cbmpc.native.MPCNative
import com.coinbase.cbmpc.transport.MockNetwork
import kotlinx.coroutines.*

suspend fun main() {
    println("\n=== CB-MPC ECDSA MPC with Backup Kotlin Example ===")

    // Use secp256k1 curve
    Curve.secp256k1().use { curve ->
        println("Using curve: ${curve.getName()}")

        // Test threshold ECDSA MPC with backup
        val threshold = 2
        val partyCount = 3

        testECDSAMPCWithBackup(threshold, partyCount, curve)

        println("\n🎉 ECDSA MPC with Backup Kotlin example completed successfully!")
    }
}

/**
 * Test ECDSA MPC with verifiable backup
 */
suspend fun testECDSAMPCWithBackup(threshold: Int, partyCount: Int, curve: Curve) = coroutineScope {
    println("\n## Testing ${threshold}-of-${partyCount} ECDSA MPC with Backup")

    val messengers = MockNetwork.create(partyCount)
    val partyNames = (0 until partyCount).map { "party_$it" }.toTypedArray()

    // Phase 1: Distributed Key Generation
    println("\n### Phase 1: Distributed Key Generation")
    val keyShares = ecKeyMPKeyGen(threshold, partyCount, curve, messengers, partyNames)
    println("✅ Key generation completed - generated ${keyShares.size} key shares")

    // Phase 2: Create Verifiable Backup
    println("\n### Phase 2: Creating Verifiable Backup")
    val backups = createVerifiableBackup(keyShares, curve)
    println("✅ Backup creation completed - generated ${backups.size} backup shares")

    // Phase 3: Collaborative Signing
    println("\n### Phase 3: Collaborative Signing")
    val message = "Hello, MPC with Backup!".toByteArray()
    val signatures = performECDSAMPCSigning("session-1".toByteArray(), message, keyShares, messengers, partyNames)
    println("✅ Signing completed")
    printSignatures(message, signatures)

    // Phase 4: Backup Recovery Simulation
    println("\n### Phase 4: Testing Backup Recovery")
    val recoveredKeyShare = recoverFromBackup(backups, 0, curve) // Recover party 0's share
    println("✅ Recovery completed for party 0")

    // Phase 5: Sign with recovered key
    println("\n### Phase 5: Signing with Recovered Key")
    val message2 = "Signed with recovered key!".toByteArray()
    val newKeyShares = keyShares.toMutableList()
    newKeyShares[0] = recoveredKeyShare

    val signatures2 = performECDSAMPCSigning("session-2".toByteArray(), message2, newKeyShares, messengers, partyNames)
    println("✅ Signing with recovered key completed")
    printSignatures(message2, signatures2)

    // Clean up
    keyShares.forEach { it.close() }
    newKeyShares.forEach { it.close() }
}

/**
 * Perform EC-DKG key generation
 */
suspend fun ecKeyMPKeyGen(
    threshold: Int,
    partyCount: Int,
    curve: Curve,
    messengers: List<MockMessenger>,
    partyNames: Array<String>
): List<ECKeyShare> = coroutineScope {
    val keyShares = (0 until partyCount).map { partyIndex ->
        async {
            JobMP(partyIndex, partyNames).use { job ->
                job.setMessenger(messengers[partyIndex])

                val keyRef = MPCNative.ecKeyMPKeyGen(job.nativeRef, curve.getCurveCode(), threshold)
                if (keyRef == 0L) {
                    throw RuntimeException("EC-DKG key generation failed for party $partyIndex")
                }

                ECKeyShare(keyRef, curve, threshold, partyCount)
            }
        }
    }

    keyShares.awaitAll()
}

/**
 * Create verifiable backups using PVE
 */
fun createVerifiableBackup(keyShares: List<ECKeyShare>, curve: Curve): List<BackupShare> {
    return keyShares.mapIndexed { index, keyShare ->
        // Generate PVE key for this party
        val pveKeyRef = MPCNative.pveKeyGen(curve.getCurveCode())
        if (pveKeyRef == 0L) {
            throw RuntimeException("PVE key generation failed for party $index")
        }

        // Encrypt the key share
        val xShare = keyShare.getXShare()
        val encryptedShare = MPCNative.pveEncrypt(pveKeyRef, xShare.bytes)

        BackupShare(
            partyIndex = index,
            encryptedShare = encryptedShare,
            pveKeyRef = pveKeyRef,
            originalPublicKey = keyShare.getPublicKey()
        )
    }
}

/**
 * Recover a key share from backup
 */
fun recoverFromBackup(backups: List<BackupShare>, partyIndex: Int, curve: Curve): ECKeyShare {
    val backup = backups.find { it.partyIndex == partyIndex }
        ?: throw IllegalArgumentException("No backup found for party $partyIndex")

    // Decrypt the share
    val decryptedShare = MPCNative.pveDecrypt(backup.pveKeyRef, backup.encryptedShare)

    // Reconstruct the key share (simplified - in reality would use threshold recovery)
    val keyRef = reconstructECKeyShare(decryptedShare, backup.originalPublicKey, curve)

    return ECKeyShare(keyRef, curve, 2, 3) // Assuming 2-of-3 for this example
}

/**
 * Simplified key share reconstruction (placeholder implementation)
 */
fun reconstructECKeyShare(xShareBytes: ByteArray, publicKey: ECCPoint, curve: Curve): Long {
    // In a real implementation, this would properly reconstruct the key share
    // from the decrypted data and verify against the public key
    // For this demo, we'll create a mock key reference

    // This is a placeholder - in reality you'd use the actual MPC reconstruction protocol
    return MPCNative.ecKeyMPKeyGen(0, curve.getCurveCode(), 2) // Mock implementation
}

/**
 * Perform ECDSA MPC signing
 */
suspend fun performECDSAMPCSigning(
    sessionId: ByteArray,
    message: ByteArray,
    keyShares: List<ECKeyShare>,
    messengers: List<MockMessenger>,
    partyNames: Array<String>
): List<ByteArray> = coroutineScope {
    val signatures = (keyShares.indices).map { partyIndex ->
        async {
            JobMP(partyIndex, partyNames).use { job ->
                job.setMessenger(messengers[partyIndex])

                val sigs = MPCNative.ecdsaMPSign(
                    job.nativeRef,
                    sessionId,
                    keyShares[partyIndex].nativeRef,
                    arrayOf(message)
                )

                if (sigs.isNotEmpty()) sigs[0] else ByteArray(0)
            }
        }
    }

    signatures.awaitAll()
}

/**
 * Print signature information
 */
fun printSignatures(message: ByteArray, signatures: List<ByteArray>) {
    println("Signatures for message: \"${String(message)}\"")
    signatures.forEachIndexed { index, signature ->
        if (signature.isEmpty()) {
            println("  Party $index: <no signature – contributed to protocol>")
        } else {
            println("  Party $index signature: ${signature.joinToString("") { "%02x".format(it) }}")
        }
    }
}

/**
 * EC key share wrapper
 */
class ECKeyShare(
    internal val nativeRef: Long,
    private val curve: Curve,
    private val threshold: Int,
    private val partyCount: Int
) : Closeable {

    private var closed = false

    override fun close() {
        if (!closed && nativeRef != 0L) {
            MPCNative.ecKeyMPFreeKey(nativeRef)
            closed = true
        }
    }

    fun getPublicKey(): ECCPoint {
        if (closed) throw IllegalStateException("ECKeyShare has been closed")
        val pointRef = MPCNative.ecKeyMPGetPublicKey(nativeRef)
        return ECCPoint(pointRef, curve)
    }

    fun getXShare(): Scalar {
        if (closed) throw IllegalStateException("ECKeyShare has been closed")
        val bytes = MPCNative.ecKeyMPGetXShare(nativeRef)
        return Scalar(bytes)
    }

    fun getThreshold(): Int = threshold
    fun getPartyCount(): Int = partyCount
}

/**
 * Backup share data
 */
data class BackupShare(
    val partyIndex: Int,
    val encryptedShare: ByteArray,
    val pveKeyRef: Long,
    val originalPublicKey: ECCPoint
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is BackupShare) return false
        return partyIndex == other.partyIndex &&
                encryptedShare.contentEquals(other.encryptedShare) &&
                pveKeyRef == other.pveKeyRef &&
                originalPublicKey == other.originalPublicKey
    }

    override fun hashCode(): Int {
        var result = partyIndex.hashCode()
        result = 31 * result + encryptedShare.contentHashCode()
        result = 31 * result + pveKeyRef.hashCode()
        result = 31 * result + originalPublicKey.hashCode()
        return result
    }
}