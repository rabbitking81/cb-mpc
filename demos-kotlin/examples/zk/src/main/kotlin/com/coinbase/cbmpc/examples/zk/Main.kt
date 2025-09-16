package com.coinbase.cbmpc.examples.zk

import com.coinbase.cbmpc.curve.Curve
import com.coinbase.cbmpc.zk.ZK

suspend fun main() {
    println("\n=== CB-MPC Zero-Knowledge Discrete Logarithm Kotlin Example ===")

    // Use the secp256k1 curve for this demo (any supported curve works)
    Curve.secp256k1().use { curve ->
        println("Generated curve: ${curve.getName()}")

        // Generate a random key pair (w, W = w·G)
        val keyPair = curve.generateKeyPair()
        keyPair.use {
            println("Generated key pair on ${curve.getName()} – witness length: ${keyPair.privateKey.size} bytes")

            // Create a proof
            val sessionID = "example-session".toByteArray()
            val auxiliary = 2025L

            val proveRequest = ZK.UCDLProveRequest(
                publicKey = keyPair.publicKey,
                witness = keyPair.privateKey,
                sessionId = sessionID,
                auxiliary = auxiliary
            )

            val proveResponse = ZK.ucldProve(proveRequest)
            println("Proof generated – ${proveResponse.proof.size} bytes")

            // Verify the proof
            val verifyRequest = ZK.UCDLVerifyRequest(
                publicKey = keyPair.publicKey,
                proof = proveResponse.proof,
                sessionId = sessionID,
                auxiliary = auxiliary
            )

            val verifyResponse = ZK.ucldVerify(verifyRequest)
            if (!verifyResponse.valid) {
                println("❌ proof verification failed")
                return
            }

            println("✅ Proof verified successfully")

            // Test with wrong auxiliary data (should fail)
            println("\n## Testing proof verification with wrong auxiliary data")
            val wrongVerifyRequest = verifyRequest.copy(auxiliary = 9999L)
            val wrongVerifyResponse = ZK.ucldVerify(wrongVerifyRequest)

            if (wrongVerifyResponse.valid) {
                println("❌ Verification should have failed with wrong auxiliary data!")
            } else {
                println("✅ Verification correctly failed with wrong auxiliary data")
            }

            // Test Schnorr proof as well
            println("\n## Testing Schnorr proof")
            val message = "Hello, Zero-Knowledge!".toByteArray()

            val schnorrProveRequest = ZK.SchnorrProveRequest(
                publicKey = keyPair.publicKey,
                privateKey = keyPair.privateKey,
                message = message,
                sessionId = sessionID
            )

            val schnorrProveResponse = ZK.schnorrProve(schnorrProveRequest)
            println("Schnorr proof generated – ${schnorrProveResponse.proof.size} bytes")

            val schnorrVerifyRequest = ZK.SchnorrVerifyRequest(
                publicKey = keyPair.publicKey,
                proof = schnorrProveResponse.proof,
                message = message,
                sessionId = sessionID
            )

            val schnorrVerifyResponse = ZK.schnorrVerify(schnorrVerifyRequest)
            if (!schnorrVerifyResponse.valid) {
                println("❌ Schnorr proof verification failed")
                return
            }

            println("✅ Schnorr proof verified successfully")

            println("\n🎉 Zero-Knowledge proof Kotlin example completed successfully!")
        }
    }
}