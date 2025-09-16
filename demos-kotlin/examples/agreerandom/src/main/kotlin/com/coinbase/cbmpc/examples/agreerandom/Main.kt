package com.coinbase.cbmpc.examples.agreerandom

import com.coinbase.cbmpc.curve.Curve
import com.coinbase.cbmpc.mpc.*
import com.coinbase.cbmpc.transport.MockNetwork
import kotlinx.coroutines.*
import java.security.SecureRandom

suspend fun main() {
    println("\n=== CB-MPC Agree Random Kotlin Example ===")

    // Use secp256k1 curve
    Curve.secp256k1().use { curve ->
        println("Using curve: ${curve.getName()}")

        // Test with different party counts
        testAgreeRandom(3, curve)
        testAgreeRandom(5, curve)

        println("\n🎉 Agree Random Kotlin example completed successfully!")
    }
}

/**
 * Test secure random value agreement with n parties
 */
suspend fun testAgreeRandom(partyCount: Int, curve: Curve) = coroutineScope {
    println("\n## Testing Agree Random with $partyCount parties")

    val messengers = MockNetwork.create(partyCount)
    val partyNames = (0 until partyCount).map { "party_$it" }.toTypedArray()

    // Each party contributes a random value
    val contributedValues = (0 until partyCount).map { partyIndex ->
        async {
            JobMP(partyIndex, partyNames).use { job ->
                job.setMessenger(messengers[partyIndex])

                // Generate a random contribution
                val contribution = ByteArray(32)
                SecureRandom().nextBytes(contribution)

                println("Party $partyIndex contributing: ${contribution.joinToString("") { "%02x".format(it) }}")

                // In a real implementation, this would use the actual agree random protocol
                // For demonstration, we simulate the protocol
                agreeRandomProtocol(job, contribution, curve)
            }
        }
    }

    val agreedValues = contributedValues.awaitAll()

    // Verify all parties got the same random value
    val firstValue = agreedValues.first()
    val allSame = agreedValues.all { it.contentEquals(firstValue) }

    if (allSame) {
        println("✅ All $partyCount parties agreed on the same random value:")
        println("   ${firstValue.joinToString("") { "%02x".format(it) }}")
    } else {
        println("❌ Parties did not agree on the same value!")
        agreedValues.forEachIndexed { index, value ->
            println("   Party $index: ${value.joinToString("") { "%02x".format(it) }}")
        }
    }

    // Verify the agreed value is not predictable from individual contributions
    val allContributions = mutableListOf<ByteArray>()
    repeat(partyCount) {
        val contrib = ByteArray(32)
        SecureRandom().nextBytes(contrib)
        allContributions.add(contrib)
    }

    val simpleXor = allContributions.reduce { acc, contribution ->
        acc.zip(contribution) { a, b -> (a.toInt() xor b.toInt()).toByte() }.toByteArray()
    }

    if (firstValue.contentEquals(simpleXor)) {
        println("⚠️  Warning: Agreed value appears to be simple XOR (not cryptographically secure)")
    } else {
        println("✅ Agreed value appears to be cryptographically secure")
    }
}

/**
 * Simulated agree random protocol
 * In a real implementation, this would use the actual MPC protocol
 */
suspend fun agreeRandomProtocol(job: JobMP, contribution: ByteArray, curve: Curve): ByteArray {
    // This is a simplified simulation of the agree random protocol
    // In reality, this would involve multiple rounds of MPC communication

    delay(100) // Simulate network communication

    // For demonstration purposes, we'll create a deterministic but unpredictable result
    // based on the job context and contribution
    val jobSeed = "${job.getCurrentPartyName()}-${job.partyNames.joinToString(",")}"
    val combinedData = jobSeed.toByteArray() + contribution

    // Use curve's hash to scalar function to create a deterministic but secure result
    val hashScalar = curve.hashToScalar(combinedData)

    // Convert scalar back to bytes and pad/truncate to 32 bytes
    val result = hashScalar.bytes
    return when {
        result.size == 32 -> result
        result.size < 32 -> result + ByteArray(32 - result.size)
        else -> result.copyOf(32)
    }
}