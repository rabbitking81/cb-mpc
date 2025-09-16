package com.coinbase.cbmpc.examples.ecdsa2pc

import com.coinbase.cbmpc.curve.Curve
import com.coinbase.cbmpc.mpc.*
import com.coinbase.cbmpc.transport.MockNetwork
import kotlinx.coroutines.*

suspend fun main() {
    println("\n=== CB-MPC ECDSA 2PC Kotlin Example ===")

    // Initialize the secp256k1 curve implementation
    Curve.secp256k1().use { curve ->
        println("## Running ECDSA 2PC key generation only")

        val keyGenResponses = keyGenWithMockNet(curve)
        println("✅ Key generation completed")
        println("Generated ${keyGenResponses.size} key shares for future use")

        printKeyShares("Initial key shares", keyGenResponses)

        // === Signing round 1 ===
        val message1 = "Hello, CB-MPC!".toByteArray()
        println("\n## Running first collaborative signing round")
        val firstSigResponses = signWithMockNet("session-1".toByteArray(), message1, keyGenResponses)
        printSignatures(message1, firstSigResponses)

        // === Refresh ===
        println("\n## Running key refresh (re-share)")
        val refreshResponses = refreshWithMockNet(keyGenResponses)
        println("✅ Refresh completed – parties now hold new key shares")
        printKeyShares("Refreshed key shares", refreshResponses)

        // === Signing round 2 ===
        val message2 = "Fresh signing after refresh!".toByteArray()
        println("\n## Running second collaborative signing round")
        val secondSigResponses = signWithMockNet("session-2".toByteArray(), message2, refreshResponses)
        printSignatures(message2, secondSigResponses)

        println("🎉 ECDSA 2PC Kotlin example completed successfully!")

        // Clean up key shares
        keyGenResponses.forEach { it.keyShare.close() }
        refreshResponses.forEach { it.keyShare.close() }
    }
}

/**
 * Perform distributed key generation using mock network
 */
suspend fun keyGenWithMockNet(curve: Curve): List<ECDSA2PC.KeyGenResponse> = coroutineScope {
    val nParties = 2
    val messengers = MockNetwork.create(nParties)
    val partyNames = arrayOf("party_0", "party_1")

    val responses = (0 until nParties).map { partyIndex ->
        async {
            Job2P(partyIndex, partyNames).use { job ->
                job.setMessenger(messengers[partyIndex])

                ECDSA2PC.keyGen(job, ECDSA2PC.KeyGenRequest(curve))
            }
        }
    }

    responses.awaitAll()
}

/**
 * Perform collaborative signing using mock network
 */
suspend fun signWithMockNet(
    sessionId: ByteArray,
    message: ByteArray,
    keyGenResponses: List<ECDSA2PC.KeyGenResponse>
): List<ECDSA2PC.SignResponse> = coroutineScope {
    require(keyGenResponses.size == 2) { "Need exactly 2 key shares, got ${keyGenResponses.size}" }

    val nParties = 2
    val messengers = MockNetwork.create(nParties)
    val partyNames = arrayOf("party_0", "party_1")

    val responses = (0 until nParties).map { partyIndex ->
        async {
            Job2P(partyIndex, partyNames).use { job ->
                job.setMessenger(messengers[partyIndex])

                ECDSA2PC.sign(
                    job, ECDSA2PC.SignRequest(
                        sessionId = sessionId,
                        keyShare = keyGenResponses[partyIndex].keyShare,
                        message = message
                    )
                )
            }
        }
    }

    responses.awaitAll()
}

/**
 * Perform key refresh using mock network
 */
suspend fun refreshWithMockNet(
    oldKeyGenResponses: List<ECDSA2PC.KeyGenResponse>
): List<ECDSA2PC.KeyGenResponse> = coroutineScope {
    require(oldKeyGenResponses.size == 2) { "Need exactly 2 key shares, got ${oldKeyGenResponses.size}" }

    val nParties = 2
    val messengers = MockNetwork.create(nParties)
    val partyNames = arrayOf("party_0", "party_1")

    val responses = (0 until nParties).map { partyIndex ->
        async {
            Job2P(partyIndex, partyNames).use { job ->
                job.setMessenger(messengers[partyIndex])

                val refreshResponse = ECDSA2PC.refresh(
                    job, ECDSA2PC.RefreshRequest(oldKeyGenResponses[partyIndex].keyShare)
                )

                ECDSA2PC.KeyGenResponse(refreshResponse.newKeyShare)
            }
        }
    }

    responses.awaitAll()
}

/**
 * Print key share information
 */
fun printKeyShares(title: String, keyGenResponses: List<ECDSA2PC.KeyGenResponse>) {
    println("\n### $title")
    for (resp in keyGenResponses) {
        val share = resp.keyShare
        val roleIdx = share.getRoleIndex()
        println("KeyShare: $share")
        println("RoleIndex: $roleIdx")

        val xShare = share.getXShare()
        println("Party $roleIdx: x_i = ${xShare.toHex()}")

        share.getPublicKey().use { publicKey ->
            println("Party $roleIdx: Q    = ${publicKey.toBytes(true).joinToString("") { "%02x".format(it) }}")
        }
    }
}

/**
 * Print signature information
 */
fun printSignatures(message: ByteArray, signResponses: List<ECDSA2PC.SignResponse>) {
    println("\nSignatures for message: \"${String(message)}\"")
    for ((i, resp) in signResponses.withIndex()) {
        if (resp.signature.isEmpty()) {
            println("Party $i: <no signature – contributed to protocol>")
            continue
        }
        println("Party $i signature: ${resp.signature.joinToString("") { "%02x".format(it) }}")
    }
}